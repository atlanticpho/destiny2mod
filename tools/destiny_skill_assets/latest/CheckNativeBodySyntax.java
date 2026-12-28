import com.sun.source.util.JavacTask;
import java.util.List;
import javax.tools.*;

/** Parse only; deliberately does not imply project type analysis or a build. */
class CheckNativeBodySyntax {
    public static void main(String[] args) throws Exception {
        var compiler=ToolProvider.getSystemJavaCompiler();
        var diagnostics=new DiagnosticCollector<JavaFileObject>();
        try(var files=compiler.getStandardFileManager(diagnostics,null,null)) {
            var task=(JavacTask)compiler.getTask(null,files,diagnostics,List.of("-proc:none"),null,files.getJavaFileObjectsFromStrings(List.of(args)));
            int count=0;for(var parsed:task.parse())count++;
            var errors=diagnostics.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).toList();
            for(var error:errors)System.out.println(error);
            System.out.println("Syntax parsed "+count+" files; errors="+errors.size()+". No type analysis, packaging or game execution.");
            if(!errors.isEmpty())System.exit(1);
        }
    }
}
