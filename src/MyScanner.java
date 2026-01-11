import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MyScanner {

    private final String sourceCode;
    private int cursor = 0;
    private char currentChar;
    private int currentLine = 1;

    public MyScanner(String fileName) throws IOException {
        sourceCode = Files.readString(Path.of(fileName), StandardCharsets.UTF_8);
        currentChar = nextChar();
    }

    public int getCurrentLine() {
        return currentLine;
    }

    public Token getToken() {
        skipWhitespaceAndNewLines();

        if (isAtEnd()) {
            return new Token("$", TokenType.endOfFile);
        }

        switch (currentChar) {
            case '/':
                return handleSlash();
            case '(': 
            case ')':
            case '*':
            case '%':
            case '!':
            case ';':
            case ',':
            case '{':
            case '}':
                return consumeCurrentAndReturn(String.valueOf(currentChar));

            case '=':
                if (matchNext('=')) {
                    return new Token("==", TokenType.specialToken);
                }
                return consumeCurrentAndReturn("=");
            case '+':
                if (matchNext('+')) {
                    return new Token("++", TokenType.specialToken);
                }
                return consumeCurrentAndReturn("+");
            case '-':
                if (matchNext('-')) {
                    return new Token("--", TokenType.specialToken);
                }
                return consumeCurrentAndReturn("-");
            case '&':
                if (matchNext('&')) {
                    return new Token("&&", TokenType.specialToken);
                }
                throw new IllegalStateException("Unexpected '&' at line " + currentLine);
            case '|':
                if (matchNext('|')) {
                    return new Token("||", TokenType.specialToken);
                }
                throw new IllegalStateException("Unexpected '|' at line " + currentLine);
            case '>':
                if (matchNext('=')) {
                    return new Token(">=", TokenType.specialToken);
                }
                return consumeCurrentAndReturn(">");
            case '<':
                if (matchNext('=')) {
                    return new Token("<=", TokenType.specialToken);
                }
                return consumeCurrentAndReturn("<");
            case '$':
                currentChar = nextChar();
                return new Token("$", TokenType.endOfFile);
            case '"':
                return stringToken();
            default:
                return readIdentifierOrNumber();
        }
    }

    private Token handleSlash() {
        if (peek() == '/') {
            skipLineComment();
            return getToken();
        }
        if (peek() == '*') {
            skipBlockComment();
            return getToken();
        }
        currentChar = nextChar();
        return new Token("/", TokenType.specialToken);
    }

    private void skipLineComment() {
        while (currentChar != '\n' && !isAtEnd()) {
            currentChar = nextChar();
        }
    }

    private void skipBlockComment() {
        nextChar(); // consume '*'
        currentChar = nextChar();
        boolean closed = false;
        while (!isAtEnd()) {
            if (currentChar == '\n') {
                currentLine++;
            }
            if (currentChar == '*' && peek() == '/') {
                currentChar = nextChar();
                closed = true;
                break;
            }
            currentChar = nextChar();
        }
        if (!closed) {
            throw new IllegalStateException("Unterminated block comment at line " + currentLine);
        }
    }

    private Token stringToken() {
        StringBuilder value = new StringBuilder();
        currentChar = nextChar();
        while (currentChar != '"' && !isAtEnd()) {
            if (currentChar == '\n') {
                currentLine++;
            }
            value.append(currentChar);
            currentChar = nextChar();
        }
        if (isAtEnd()) {
            throw new IllegalStateException("Unterminated string literal at line " + currentLine);
        }
        currentChar = nextChar();
        return new Token(value.toString(), TokenType.string);
    }

    private Token readIdentifierOrNumber() {
        StringBuilder value = new StringBuilder();
        int dotCount = 0;

        while (Character.isLetterOrDigit(currentChar) || currentChar == '_' || currentChar == '.') {
            if (currentChar == '.') {
                dotCount++;
            }
            value.append(currentChar);
            currentChar = nextChar();
        }

        if (value.length() == 0) {
            throw new IllegalStateException("Unexpected character '" + currentChar + "' at line " + currentLine);
        }

        String tokenValue = value.toString();

        if (isKeyword(tokenValue)) {
            return new Token(tokenValue, TokenType.keyWord);
        }

        if (Character.isDigit(tokenValue.charAt(0))) {
            if (dotCount > 1 || !tokenValue.chars().allMatch(ch -> Character.isDigit(ch) || ch == '.')) {
                throw new IllegalStateException("Invalid numeric literal '" + tokenValue + "' at line " + currentLine);
            }
            return new Token(tokenValue, TokenType.num);
        }

        if (dotCount == 0 && (Character.isLetter(tokenValue.charAt(0)) || tokenValue.charAt(0) == '_')) {
            return new Token(tokenValue, TokenType.id);
        }

        throw new IllegalStateException("Unrecognized token '" + tokenValue + "' at line " + currentLine);
    }

    private Token consumeCurrentAndReturn(String value) {
        Token token = new Token(value, TokenType.specialToken);
        currentChar = nextChar();
        return token;
    }

    private void skipWhitespaceAndNewLines() {
        while (currentChar == ' ' || currentChar == '\t' || currentChar == '\r' || currentChar == '\n') {
            if (currentChar == '\n') {
                currentLine++;
            }
            currentChar = nextChar();
        }
    }

    private boolean isKeyword(String keyWord) {
        for (KeyWord kw : KeyWord.values()) {
            if (kw.getDesc().equals(keyWord)) {
                return true;
            }
        }
        return false;
    }

    private char peek() {
        if (cursor < sourceCode.length()) {
            return sourceCode.charAt(cursor);
        }
        return Character.MIN_VALUE;
    }

    private boolean matchNext(char expected) {
        if (peek() == expected) {
            nextChar();
            currentChar = nextChar();
            return true;
        }
        currentChar = nextChar();
        return false;
    }

    private char nextChar() {
        if (cursor < sourceCode.length()) {
            return sourceCode.charAt(cursor++);
        }
        return Character.MIN_VALUE;
    }

    private boolean isAtEnd() {
        return currentChar == Character.MIN_VALUE;
    }
}
