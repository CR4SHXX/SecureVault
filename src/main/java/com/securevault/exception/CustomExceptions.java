package com.securevault.exception;

public class CustomExceptions {
    public static class UserNotFoundException extends Exception {
        public UserNotFoundException(String message) { super(message); }
    }

    public static class InvalidPasswordException extends Exception {
        public InvalidPasswordException(String message) { super(message); }
    }

    public static class DatabaseConnectionException extends Exception {
        public DatabaseConnectionException(String message) { super(message); }
    }

    public static class CSVImportException extends Exception {
        public CSVImportException(String message) { super(message); }
    }

    public static class SocketConnectionException extends Exception {
        public SocketConnectionException(String message) { super(message); }
    }

    public static class DuplicateUsernameException extends Exception {
        public DuplicateUsernameException(String message) { super(message); }
    }
}
