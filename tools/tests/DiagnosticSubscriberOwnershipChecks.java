package com.atlanticpho.destiny2mod.validation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

/** Inspects the generated diagnostic addon without loading any addon or MC
 * class. Subscriber counts are observations, never an assumed listener list. */
public final class DiagnosticSubscriberOwnershipChecks {
    private static final String SUBSCRIBER="Lnet/neoforged/fml/common/EventBusSubscriber;";
    private static final String MOD="Lnet/neoforged/fml/common/Mod;";
    private static final String METADATA="META-INF/neoforge.mods.toml";
    private final String expected;
    private final List<String> errors=new ArrayList<>();
    private int classes,subscribers,subscriberExpected,subscriberUnspecified,mods,metadataMods;

    private DiagnosticSubscriberOwnershipChecks(String expected){this.expected=expected;}

    private void inspectClass(String entry,byte[] bytes){
        var reader=new ClassReader(bytes);String owner=reader.getClassName().replace('/','.');classes++;
        reader.accept(new ClassVisitor(Opcodes.ASM9){
            @Override public AnnotationVisitor visitAnnotation(String descriptor,boolean visible){
                boolean subscriber=SUBSCRIBER.equals(descriptor);
                if(!subscriber&&!MOD.equals(descriptor))return null;
                if(subscriber)subscribers++;else mods++;
                return new AnnotationVisitor(Opcodes.ASM9){
                    Object value;boolean explicit;
                    @Override public void visit(String name,Object raw){
                        if(name.equals(subscriber?"modid":"value")){value=raw;explicit=true;}
                    }
                    @Override public void visitEnd(){
                        String annotation=subscriber?"@EventBusSubscriber.modid":"@Mod.value";
                        if(subscriber&&(!explicit||"".equals(value))){subscriberUnspecified++;return;}
                        if(expected.equals(value)){if(subscriber)subscriberExpected++;return;}
                        errors.add(owner+" ["+entry+"]: "+annotation+"="+(explicit?String.valueOf(value):"<omitted>")
                            +"; expected "+expected+(subscriber?" or an empty/omitted modid":""));
                    }
                };
            }
        },ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
    }

    /** The diagnostic generator emits literal [[mods]] entries and quoted,
     * single-line modId values. Multiline descriptions are skipped as strings,
     * so a line resembling a section inside a description is never a mod. */
    private void inspectMetadata(String metadata){
        boolean inMods=false;String multiline=null;int lineNumber=0;
        if(metadata.startsWith("\uFEFF"))metadata=metadata.substring(1);
        for(String raw:metadata.split("\\R",-1)){
            lineNumber++;
            if(multiline!=null){
                int end=raw.indexOf(multiline);if(end<0)continue;
                raw=raw.substring(end+3);multiline=null;
            }
            String line=withoutComment(raw).trim();if(line.isEmpty())continue;
            int doubleTriple=line.indexOf("\"\"\""),singleTriple=line.indexOf("'''");
            int triple=doubleTriple<0?singleTriple:singleTriple<0?doubleTriple:Math.min(doubleTriple,singleTriple);
            if(triple>=0){
                String delimiter=line.startsWith("\"\"\"",triple)?"\"\"\"":"'''";
                if(line.indexOf(delimiter,triple+3)<0)multiline=delimiter;
                if(inMods&&line.substring(0,triple).trim().startsWith("modId"))
                    errors.add(METADATA+":"+lineNumber+": generated modId must be a single-line quoted string");
                continue;
            }
            if(line.startsWith("[")){inMods=line.equals("[[mods]]");continue;}
            if(!inMods)continue;
            int equals=line.indexOf('=');if(equals<0||!line.substring(0,equals).trim().equals("modId"))continue;
            metadataMods++;String source=line.substring(equals+1).trim();
            String value;
            try{value=quotedValue(source);}catch(IllegalArgumentException invalid){
                errors.add(METADATA+":"+lineNumber+": "+invalid.getMessage());continue;
            }
            if(!expected.equals(value))errors.add(METADATA+":"+lineNumber+": [[mods]].modId="+value+"; expected "+expected);
        }
        if(metadataMods==0)errors.add(METADATA+": no [[mods]] modId declaration found");
    }

    private static String withoutComment(String line){
        char quote=0;boolean escaped=false;
        for(int i=0;i<line.length();i++){
            char ch=line.charAt(i);
            if(quote=='"'&&escaped){escaped=false;continue;}
            if(quote=='"'&&ch=='\\'){escaped=true;continue;}
            if(quote!=0){if(ch==quote)quote=0;continue;}
            if(ch=='\''||ch=='"')quote=ch;else if(ch=='#')return line.substring(0,i);
        }
        return line;
    }
    private static String quotedValue(String source){
        if(source.length()<2)throw new IllegalArgumentException("modId is not a quoted string");
        char quote=source.charAt(0);
        if((quote!='\''&&quote!='"')||source.charAt(source.length()-1)!=quote)
            throw new IllegalArgumentException("modId is not a complete quoted string");
        String value=source.substring(1,source.length()-1);
        if(quote=='\'')return value;
        var decoded=new StringBuilder();
        for(int i=0;i<value.length();i++){
            char ch=value.charAt(i);if(ch!='\\'){decoded.append(ch);continue;}
            if(++i==value.length())throw new IllegalArgumentException("Incomplete modId escape");
            char escape=value.charAt(i);
            switch(escape){
                case '"','\\'->decoded.append(escape);
                case 'b'->decoded.append('\b');case 't'->decoded.append('\t');case 'n'->decoded.append('\n');
                case 'f'->decoded.append('\f');case 'r'->decoded.append('\r');
                case 'u','U'->{
                    int length=escape=='u'?4:8;if(i+length>=value.length())throw new IllegalArgumentException("Incomplete modId Unicode escape");
                    try{decoded.appendCodePoint(Integer.parseUnsignedInt(value.substring(i+1,i+1+length),16));}
                    catch(IllegalArgumentException invalid){throw new IllegalArgumentException("Invalid modId Unicode escape",invalid);}
                    i+=length;
                }
                default->throw new IllegalArgumentException("Invalid modId escape "+escape);
            }
        }
        return decoded.toString();
    }

    public static void main(String[] args)throws IOException{
        if(args.length!=2||args[1].isBlank())throw new IllegalArgumentException("addon.jar expectedModId");
        var checks=new DiagnosticSubscriberOwnershipChecks(args[1]);
        try(var jar=new ZipFile(Path.of(args[0]).toFile())){
            var metadata=jar.getEntry(METADATA);
            if(metadata==null)checks.errors.add(METADATA+": missing addon metadata");
            else try(var input=jar.getInputStream(metadata)){checks.inspectMetadata(new String(input.readAllBytes(),StandardCharsets.UTF_8));}
            var entries=jar.entries();while(entries.hasMoreElements()){
                var entry=entries.nextElement();if(entry.isDirectory()||!entry.getName().endsWith(".class"))continue;
                try(var input=jar.getInputStream(entry)){checks.inspectClass(entry.getName(),input.readAllBytes());}
                catch(IllegalArgumentException invalid){checks.errors.add(entry.getName()+": unreadable class: "+invalid.getMessage());}
            }
        }
        System.out.println("DiagnosticSubscriberOwnershipChecks "+(checks.errors.isEmpty()?"PASS":"FAIL")
            +" classes="+checks.classes+" subscribers="+checks.subscribers+" subscriber_expected="+checks.subscriberExpected
            +" subscriber_empty_or_omitted="+checks.subscriberUnspecified+" mod_annotations="+checks.mods
            +" metadata_mods="+checks.metadataMods+" errors="+checks.errors.size()+" expected_mod_id="+checks.expected);
        checks.errors.forEach(System.err::println);
        if(!checks.errors.isEmpty())System.exit(1);
    }
}
