package info.kgeorgiy.ja.Seleznev.bank;

public interface Person {
    String getFirstName();
    String getLastName();
    String getPassport();
    Account getAccount();
    Account createAccount();
}
