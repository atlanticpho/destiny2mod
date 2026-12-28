package com.atlanticpho.destiny2mod.client.render;

import java.util.regex.Pattern;

/** Short-lived source matching during Iris pipeline construction. */
final class PhotonShaderSource {
    private static final Pattern COMMENTS = Pattern.compile("/\\*.*?\\*/|//[^\\r\\n]*", Pattern.DOTALL);

    private PhotonShaderSource() {}

    // A required literal in a clean-source regex can only be split by a block
    // comment. Removing a line comment leaves its line terminator in place.
    static boolean mayContain(String source, String literal) {
        return source.contains(literal) || source.contains("/*");
    }

    static String clean(String source) {
        return COMMENTS.matcher(source).replaceAll(match -> {
            String text=match.group();
            var blank=new StringBuilder(" ");
            for(int i=0;i<text.length();i++){
                char c=text.charAt(i);
                if(c=='\r'||c=='\n')blank.append(c);
            }
            return blank.toString();
        });
    }

    // Same six ASCII characters as default Java \s. Avoid a Matcher replacement
    // and its temporary builder per run of whitespace in preprocessed shaders.
    static String compact(String clean) {
        var result = new StringBuilder(clean.length());
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (c != ' ' && (c < '\t' || c > '\r')) result.append(c);
        }
        return result.toString();
    }
}
