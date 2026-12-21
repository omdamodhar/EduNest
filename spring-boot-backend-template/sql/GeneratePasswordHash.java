import java.io.Console;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;

class GeneratePasswordHash {
    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Run this helper in an interactive PowerShell terminal.");
            System.exit(1);
        }

        char[] password = console.readPassword("New password: ");
        if (password == null) {
            return;
        }

        try {
            CharBuffer value = CharBuffer.wrap(password);
            if (password.length < 8 || StandardCharsets.UTF_8.encode(value.duplicate()).remaining() > 72) {
                System.err.println("Use at least 8 characters and at most 72 UTF-8 bytes.");
                System.exit(1);
            }
            System.out.println(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(value));
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
