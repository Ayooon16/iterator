package edu.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: itx <mode> [<filename>]");
            return;
        }
        String mode = args[0];
        String text;
        if (args.length >= 2) {
            Path p = Path.of(args[1]);
            try {
                text = Files.readString(p);
            } catch (IOException e) {
                System.err.println("Cannot read file: " + p);
                return;
            }
        } else {
            try {
                text = new String(System.in.readAllBytes());
            } catch (IOException e) {
                System.err.println("Error reading standard input");
                return;
            }
        }
        TextSource src = new TextSource(text);
        Iterator<String> it;
        switch (mode) {
            case "c": it = src.iterator(); break;
            case "w": it = src.wordIterator(); break;
            case "sentences": it = src.sentenceIterator(); break;
            case "numbers": it = src.numberIterator(); break;
            default:
                if (mode.startsWith("regex:")) {
                    it = src.regexIterator(mode.substring("regex:".length()));
                } else {
                    System.err.println("Unknown mode: " + mode);
                    return;
                }
        }
        while (it.hasNext()) System.out.println(it.next());
    }
}