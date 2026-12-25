package com.incidentassistant.chat;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * A step question whose answer decides whether the problem is solved. goodNews: words that are
 * expected when it is solved. about: all words of the running problem and question.
 */
record ResultQuestion(Button solved, Button notSolved, String goodNews, String about) {
    private static final Pattern MISSING = Pattern.compile("\\bnot\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern STARTS_WITH_NO = Pattern.compile("^(no|not)\\b.*", Pattern.CASE_INSENSITIVE);

    /** Empty for a question about the trouble, such as "Is it still missing?". There a "yes" is bad news. */
    static Optional<ResultQuestion> of(Button solved, Button notSolved, String problem, String question) {
        if (STARTS_WITH_NO.matcher(solved.label()).matches()) return Optional.empty();
        // "receipt printing" solves "receipt not printing", but "stock showing zero" only repeats "stock showing zero"
        String goodNews = MISSING.matcher(problem).find() ? problem + " " + question : question;
        return Optional.of(new ResultQuestion(solved, notSolved, goodNews, problem + " " + question));
    }
}
