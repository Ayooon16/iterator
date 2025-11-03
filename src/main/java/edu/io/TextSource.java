package edu.io;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextSource implements Iterable<String> {

    private final String text;

    public TextSource(String text) {
        this.text = text == null ? "" : text;
    }

    @Override
    public Iterator<String> iterator() {
        return new CharIterator(text);
    }

    public Iterator<String> wordIterator() {
        return new RegexIterator(text, Pattern.compile("[\\p{L}\\p{N}]+"), false);
    }

    public Iterator<String> sentenceIterator() {
        return new RegexIterator(text, Pattern.compile("(?s).*?[\\.\\!\\?](?=\\s|$)"), true);
    }

    public Iterator<String> numberIterator() {
        return new RegexIterator(text, Pattern.compile("\\b\\d+(?:\\.\\d+)?\\b"), false);
    }

    public Iterator<String> regexIterator(String regex) {
        if (regex == null || regex.isEmpty()) return new EmptyIterator();
        return new RegexIterator(text, Pattern.compile(regex), false);
    }

    public Iterator<String> regexIterator() {
        return new EmptyIterator();
    }

    private static class CharIterator implements Iterator<String> {
        private final String s;
        private int idx = 0;
        CharIterator(String s) { this.s = s == null ? "" : s; }
        @Override public boolean hasNext() { return idx < s.length(); }
        @Override public String next() {
            if (!hasNext()) throw new NoSuchElementException();
            return String.valueOf(s.charAt(idx++));
        }
    }

    private static class RegexIterator implements Iterator<String> {
        private final Matcher matcher;
        private final boolean stripLeading;
        private String next;
        private boolean prepared;

        RegexIterator(String s, Pattern p, boolean stripLeading) {
            if (s == null) s = "";
            this.matcher = p.matcher(s);
            this.stripLeading = stripLeading;
            this.next = null;
            this.prepared = false;
        }

        private void prepare() {
            if (prepared) return;
            prepared = true;
            if (matcher.find()) {
                String m = matcher.group();
                next = stripLeading ? m.stripLeading() : m;
            } else {
                next = null;
            }
        }

        @Override public boolean hasNext() { prepare(); return next != null; }

        @Override public String next() {
            prepare();
            if (next == null) throw new NoSuchElementException();
            String r = next;
            prepared = false;
            next = null;
            return r;
        }
    }

    private static class EmptyIterator implements Iterator<String> {
        @Override public boolean hasNext() { return false; }
        @Override public String next() { throw new NoSuchElementException(); }
    }
}