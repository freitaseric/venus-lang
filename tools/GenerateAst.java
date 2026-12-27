void main(String[] args) throws IOException {
    if (args.length != 1) {
        System.err.println("Usage: generate_ast <output directory>");
        System.exit(64);
    }

    defineAst(args[0], List.of("Binary   : Expr left, Token operator, Expr right", "Grouping : Expr expression", "Literal  : Object value", "Unary    : Token operator, Expr right"));
}

void defineAst(String outputDir, List<String> types) throws IOException {
    String path = outputDir + File.separator + "Expr.java";
    PrintWriter writer = new PrintWriter(path, StandardCharsets.UTF_8);

    writer.println("package com.freitaseric.venus;");
    writer.println();
    writer.println("import java.util.List;");
    writer.println();
    writer.println("abstract class Expr {");
    defineVisitor(writer, types);
    for (String type : types) {
        String className = type.split(":")[0].trim();
        String fields = type.split(":")[1].trim();
        defineType(writer, className, fields);
    }
    writer.println();
    writer.println("\tabstract <R> R accept(Visitor<R> visitor);");
    writer.println("}");
    writer.close();
}

void defineType(PrintWriter writer, String className, String fieldList) throws IOException {
    writer.println("\tstatic class " + className + " extends Expr {");

    // Constructor.
    writer.println("\t\t" + className + "(" + fieldList + ") {");

    // Store parameters in fields.
    String[] fields = fieldList.split(", ");
    for (String field : fields) {
        String name = field.split(" ")[1];
        writer.println("\t\t\tthis." + name + " = " + name + ";");
    }

    writer.println("\t\t}");

    // Fields.
    writer.println();
    for (String field : fields) {
        writer.println("\t\tfinal " + field + ";");
    }

    writer.println("\t}");
}

void defineVisitor(PrintWriter writer, List<String> types) throws IOException {
    writer.println("\tinterface Visitor<R> {");

    for (String type : types) {
        String typeName = type.split(":")[0].trim();
        writer.println("\t\tR visit" + typeName + "Expr(" + typeName + " expr);");
    }

    writer.println("\t}");
}