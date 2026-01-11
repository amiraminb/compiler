import java.io.IOException;

public class Parser {

    private final MyScanner scanner;
    private final ParseStack parseStack;
    private Token currentToken;

    private final ParseTable parseTableBuilder;
    private final int[][] parseTable;
    private final Tables table;
    private final Token[][] rhst;

    public Parser(String sourceCode, String variablesFile, String grammerFile) throws IOException {
        scanner = new MyScanner(sourceCode);
        parseStack = new ParseStack(64);
        currentToken = scanner.getToken();

        parseTableBuilder = new ParseTable(variablesFile, grammerFile);
        parseTable = parseTableBuilder.getParseTable();
        table = new Tables(variablesFile, grammerFile);
        rhst = table.getRhstTable();

        parseStack.push(new Token("$", TokenType.endOfFile));
        parseStack.push(new Token(Actions.startValue, TokenType.VR));

        System.out.println("Compile begins...\n");
    }

    public boolean parse() {
        while (true) {
            switch (parseStack.peek().tokenType) {
                case VR:
                    Token variable = parseStack.pop();
                    int production = parseTable[parseTableBuilder.getVariableIndex(variable)][parseTableBuilder.getTerminalIndex(currentToken)];
                    if (production == -1) {
                        reportSyntaxError("Syntax error on token: " + currentToken + " for variable: " + variable);
                        return false;
                    }
                    pushRhst(production);
                    break;
                default:
                    Token stackToken = parseStack.pop();
                    if (stackToken.value.equals("$")) {
                        if (currentToken.equals(stackToken)) {
                            return true;
                        }
                        reportSyntaxError("Unexpected end of input; compiler expected: " + stackToken);
                        return false;
                    }

                    if (stackToken.tokenType != currentToken.tokenType) {
                        reportMismatch(stackToken);
                        return false;
                    }

                    if (stackToken.tokenType == TokenType.specialToken && !stackToken.value.equals(currentToken.value)) {
                        reportMismatch(stackToken);
                        return false;
                    }

                    currentToken = scanner.getToken();
                    break;
            }
        }
    }

    private void pushRhst(int productionIndex) {
        Token[] tokens = rhst[productionIndex];

        if (!tokens[1].value.equals("null")) {
            int length = 0;
            for (Token token : tokens) {
                if (token.value.equals("0")) {
                    break;
                }
                length++;
            }
            for (int i = 1; i < length; i++) {
                parseStack.push(tokens[i]);
            }
        }
    }

    private void reportSyntaxError(String message) {
        System.err.println(message + "\nLine: " + scanner.getCurrentLine());
    }

    private void reportMismatch(Token expected) {
        System.err.println("Error in line: " + scanner.getCurrentLine() + "\nToken does not match. Compiler expected: " + expected + " but saw: " + currentToken);
    }
}
