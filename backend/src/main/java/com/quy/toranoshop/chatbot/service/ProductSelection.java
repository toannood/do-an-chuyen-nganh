package com.quy.toranoshop.chatbot.service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extract the requested number of models, independently of prices, sizes and product codes. */
record ProductSelection(int count, boolean compare, String productId) {
    static final ProductSelection DEFAULT = new ProductSelection(0, false, null);
    private static final Pattern COUNT = Pattern.compile(
            "\\b([1-9]\\d?|mot|hai|ba|bon) (?:san pham|sp|mau|cai|chiec|ao|quan|polo|so mi|jeans|short)\\b");
    private static final Pattern COMPARISON = Pattern.compile("\\b(?:so sanh|khac nhau|doi chieu)\\b");

    private static final Pattern POSITION = Pattern.compile(
            "\\b(?:mau|san pham|cai|chiec) (?:(?:thu|so) (\\d+|nhat|hai|ba|tu|bon|nam)|dau tien|([1-9]\\d?))\\b");
    private static final Pattern PRODUCT_LINK = Pattern.compile("(?m)^\\h*/san-pham/([1-9]\\d*)\\h*$");

    static int position(String text) {
        Matcher match = POSITION.matcher(text);
        if (!match.find()) return -1;
        if (match.group(2) != null) return Integer.parseInt(match.group(2));
        if (match.group(1) == null) return 1;
        return switch (match.group(1)) {
            case "nhat" -> 1;
            case "hai" -> 2;
            case "ba" -> 3;
            case "tu", "bon" -> 4;
            case "nam" -> 5;
            default -> match.group(1).length() > 2 ? 0 : Integer.parseInt(match.group(1));
        };
    }

    // Preserve the visible order, even when results were sorted by price.
    static List<String> displayedIds(String reply) {
        return PRODUCT_LINK.matcher(reply).results().map(match -> match.group(1)).toList();
    }

    ProductSelection select(String id) {
        return new ProductSelection(count, compare, id);
    }

    static boolean asksToCompare(String normalized) {
        return COMPARISON.matcher(normalized).find();
    }

    static ProductSelection parse(String current, String pending) {
        boolean compare = asksToCompare(current) || asksToCompare(pending);
        int count = quantity(current);
        if (count == 0) count = quantity(pending);
        return new ProductSelection(count == 0 && compare ? 2 : count, compare, null);
    }

    private static int quantity(String text) {
        Matcher matcher = COUNT.matcher(text);
        if (!matcher.find()) return 0;
        return switch (matcher.group(1)) {
            case "mot" -> 1;
            case "hai" -> 2;
            case "ba" -> 3;
            case "bon" -> 4;
            default -> Integer.parseInt(matcher.group(1));
        };
    }
}
