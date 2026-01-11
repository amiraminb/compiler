import java.io.IOException;

public class Compiler {

    private static final String DEFAULT_SOURCE = "samples/source.txt";
    private static final String DEFAULT_VARIABLES = "samples/variables.txt";
    private static final String DEFAULT_GRAMMAR = "samples/grammar.txt";

    public static void main(String[] args) throws IOException {
        String source = args.length > 0 ? args[0] : DEFAULT_SOURCE;
        String variables = args.length > 1 ? args[1] : DEFAULT_VARIABLES;
        String grammar = args.length > 2 ? args[2] : DEFAULT_GRAMMAR;

        Parser parser = new Parser(source, variables, grammar);
        boolean success = parser.parse();
        System.out.println(success ? "Parsing completed successfully." : "Parsing failed.");
    }
}
