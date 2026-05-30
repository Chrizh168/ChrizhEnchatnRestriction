package com.chrizh.enchantrestriction.util;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class MessageFormatter {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final Pattern SPLIT_HEX_PATTERN = Pattern.compile(
            "&x&([0-9a-f])&([0-9a-f])&([0-9a-f])&([0-9a-f])&([0-9a-f])&([0-9a-f])",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern SIMPLE_HEX_PATTERN = Pattern.compile("&#([0-9a-f]{6})", Pattern.CASE_INSENSITIVE);
    private static final Pattern LEGACY_CODE_PATTERN = Pattern.compile("&([0-9a-fk-or])", Pattern.CASE_INSENSITIVE);
    private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
            Map.entry('0', "<black>"),
            Map.entry('1', "<dark_blue>"),
            Map.entry('2', "<dark_green>"),
            Map.entry('3', "<dark_aqua>"),
            Map.entry('4', "<dark_red>"),
            Map.entry('5', "<dark_purple>"),
            Map.entry('6', "<gold>"),
            Map.entry('7', "<gray>"),
            Map.entry('8', "<dark_gray>"),
            Map.entry('9', "<blue>"),
            Map.entry('a', "<green>"),
            Map.entry('b', "<aqua>"),
            Map.entry('c', "<red>"),
            Map.entry('d', "<light_purple>"),
            Map.entry('e', "<yellow>"),
            Map.entry('f', "<white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"),
            Map.entry('r', "<reset>")
    );

    private MessageFormatter() {
    }

    public static Component parse(String message) {
        return MINI_MESSAGE.deserialize(normalize(message == null ? "" : message));
    }

    private static String normalize(String message) {
        String normalized = message.replace('§', '&');
        normalized = replaceSplitHex(normalized);
        normalized = replaceSimpleHex(normalized);
        normalized = replaceLegacyCodes(normalized);
        return normalized;
    }

    private static String replaceSplitHex(String message) {
        Matcher matcher = SPLIT_HEX_PATTERN.matcher(message);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            String hex = String.format(
                    Locale.ROOT,
                    "<#%s%s%s%s%s%s>",
                    matcher.group(1),
                    matcher.group(2),
                    matcher.group(3),
                    matcher.group(4),
                    matcher.group(5),
                    matcher.group(6)
            );
            matcher.appendReplacement(builder, Matcher.quoteReplacement(hex));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    private static String replaceSimpleHex(String message) {
        Matcher matcher = SIMPLE_HEX_PATTERN.matcher(message);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(builder, Matcher.quoteReplacement("<#" + matcher.group(1) + ">"));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    private static String replaceLegacyCodes(String message) {
        Matcher matcher = LEGACY_CODE_PATTERN.matcher(message);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            char code = Character.toLowerCase(matcher.group(1).charAt(0));
            matcher.appendReplacement(builder, Matcher.quoteReplacement(LEGACY_TAGS.getOrDefault(code, "")));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }
}
