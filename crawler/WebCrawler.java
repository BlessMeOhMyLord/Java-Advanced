package info.kgeorgiy.ja.Seleznev.crawler;

import info.kgeorgiy.java.advanced.crawler.*;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.*;
import java.util.concurrent.ExecutorService;

public class WebCrawler implements NewCrawler {
    private final Downloader downloader;
    private final ExecutorService downloadService;
    private final ExecutorService extractorService;
    private final Map<String, HostManager> hosts;
    private final int perHost;

    public WebCrawler(Downloader downloader, int downloaders, int extractors, int perHost) {
        this.downloader = downloader;
        this.downloadService = Executors.newFixedThreadPool(downloaders);
        this.extractorService = Executors.newFixedThreadPool(extractors);
        this.hosts = new ConcurrentHashMap<>();
        this.perHost = perHost;
    }

    static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("No url in arg");
            return;
        }
        String url = args[0];
        int depth = args.length >= 2 ? Integer.parseInt(args[1]) : 10;
        int downloaders = args.length >= 3 ? Integer.parseInt(args[2]) : 10;
        int extractors = args.length >= 4 ? Integer.parseInt(args[3]) : 10;
        int perHost = args.length >= 5 ? Integer.parseInt(args[4]) : 10;

        Downloader downloader;
        try {
            downloader = new CachingDownloader(1);
        } catch (IOException e) {
            System.err.println("downloader error");
            return;
        }

        try (WebCrawler crawler = new WebCrawler(downloader, downloaders, extractors, perHost);) {
            Result result = crawler.download(url, depth);
            result.downloaded().forEach(System.out::println);
            result.errors().forEach((file, error) ->
                    System.out.println("file: " + file + ", error: " + error.getMessage()));
        }
    }

    private class HostManager {
        private final Queue<Runnable> waitingTasks;
        private int count;
        private final String host;

        public HostManager(String host_) {
            waitingTasks = new ConcurrentLinkedQueue<>();
            count = 0;
            host = host_;
        }

        public void add(Runnable task) {
            Runnable process = () -> {
                task.run();
                synchronized (hosts) {
                    if (waitingTasks.isEmpty()) {
                        count--;
                        if (count == 0) {
                            hosts.remove(host, this);
                        }
                    } else {
                        downloadService.submit(waitingTasks.poll());
                    }
                }
            };
            if (count < perHost) {
                count++;
                downloadService.submit(process);
            } else {
                waitingTasks.add(process);
            }
        }
    }

    private boolean checkUrl(String url, List<String> list) {
        for (String el : list) {
            if (url.contains(el)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Result download(String url, int depth, List<String> list) {
        Set<String> downloaded = ConcurrentHashMap.newKeySet();
        Set<String> visited = ConcurrentHashMap.newKeySet();
        Map<String, IOException> errors = new ConcurrentHashMap<>();

        Queue<String> currentUrls = new ConcurrentLinkedQueue<>(Collections.singleton(url));
        Queue<String> nextUrls = new ConcurrentLinkedQueue<>();

        for (int d = 1; d <= depth; d++) {
            Phaser phaser = new Phaser(1);
            for (String currentUrl : currentUrls) {
                if (!visited.add(currentUrl) || !checkUrl(currentUrl, list)) {
                    continue;
                }

                try {
                    String host = URLUtils.getHost(currentUrl);
                    synchronized (hosts) {
                        HostManager manager = hosts.computeIfAbsent(host, (_) -> new HostManager(host));
                        manager.add(newDownloadTask(currentUrl, downloaded, d < depth, errors, nextUrls, phaser));
                    }
                } catch (MalformedURLException e) {
                    addError(errors, currentUrl, e);
                }
            }

            phaser.arriveAndAwaitAdvance();

            currentUrls = new ConcurrentLinkedQueue<>(nextUrls);
            nextUrls.clear();
        }
        return new Result(new ArrayList<>(downloaded), errors);
    }

    @FunctionalInterface
    private interface CustomRunnable {
        void run() throws IOException;
    }

    private Runnable newTask(CustomRunnable task, String url, Map<String, IOException> errors, Phaser phaser) {
        phaser.register();
        return () -> {
            try {
                task.run();
            } catch (IOException e) {
                addError(errors, url, e);
            } finally {
                phaser.arriveAndDeregister();
            }
        };
    }

    private Runnable newDownloadTask(String url, Set<String> downloaded, boolean urlExtract,
                                     Map<String, IOException> errors, Queue<String> nextUrls, Phaser phaser) {
        return newTask(() -> {
            Document document = downloader.download(url);
            downloaded.add(url);
            if (urlExtract) {
                extractorService.submit(newExtractTask(document, url, errors, nextUrls, phaser));
            }
        }, url, errors, phaser);
    }

    private Runnable newExtractTask(Document document, String url, Map<String, IOException> errors,
                                    Queue<String> nextUrls, Phaser phaser) {
        return newTask(() -> {
            nextUrls.addAll(document.extractLinks());
        }, url, errors, phaser);
    }

    private void addError(Map<String, IOException> errors, String url, IOException e) {
        errors.compute(url, (key, val) -> {
            if (val == null) {
                return e;
            }
            val.addSuppressed(e);
            return val;
        });
    }

    @Override
    public void close() {
        downloadService.shutdown();
        extractorService.shutdown();
        try {
            downloadService.awaitTermination(3, TimeUnit.SECONDS);
            extractorService.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException _) {
            downloadService.shutdownNow();
            extractorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
