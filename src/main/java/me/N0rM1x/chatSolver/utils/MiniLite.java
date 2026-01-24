package me.N0rM1x.chatSolver.utils;

import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

public class MiniLite {

    public static Text parse(String input) {
        MutableText result = Text.empty();
        StringBuilder buffer = new StringBuilder();

        Deque<Style> stack = new ArrayDeque<>();
        Style current = Style.EMPTY;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (c == '<') {
                int end = input.indexOf('>', i);
                if (end == -1) {
                    buffer.append(c);
                    continue;
                }

                if (buffer.length() > 0) {
                    result.append(Text.of(buffer.toString()).copy().setStyle(current));
                    buffer.setLength(0);
                }

                String tag = input.substring(i + 1, end).trim();

                if (tag.startsWith("/")) {
                    if (!stack.isEmpty()) {
                        current = stack.pop();
                    }
                } else {
                    stack.push(current);
                    current = applyTag(current, tag);
                }

                i = end;
                continue;
            }

            buffer.append(c);
        }

        if (buffer.length() > 0) {
            result.append(Text.of(buffer.toString()).copy().setStyle(current));
        }

        return result;
    }

    private static Style applyTag(Style base, String tag) {
        tag = tag.toLowerCase(Locale.ROOT);

        if (tag.startsWith("#") && tag.length() == 7) {
            try {
                int rgb = Integer.parseInt(tag.substring(1), 16);
                return base.withColor(rgb);
            } catch (Exception ignored) {}
        }

        switch (tag) {
            case "bold":
            case "b":
                return base.withBold(true);

            case "italic":
            case "i":
                return base.withItalic(true);

            case "underlined":
            case "u":
                return base.withUnderline(true);

            case "strikethrough":
            case "st":
                return base.withStrikethrough(true);

            case "obfuscated":
            case "obf":
                return base.withObfuscated(true);

            case "reset":
            case "r":
                return Style.EMPTY;
        }

        return base;
    }

    public static Text restoreEscaped(Text text) {
        MutableText out = Text.empty().setStyle(text.getStyle());

        if (text.getContent() instanceof PlainTextContent plain) {
            String fixed = plain.string()
                    .replace("§§LT§§", "<")
                    .replace("§§GT§§", ">");
            out.append(Text.of(fixed).copy().setStyle(text.getStyle()));
        }

        for (Text sibling : text.getSiblings()) {
            out.append(restoreEscaped(sibling));
        }

        return out;
    }
}