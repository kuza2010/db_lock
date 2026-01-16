package ru.adanil.dblock.util;

import java.util.ArrayList;
import java.util.List;

public class ListUtils {

    public static <T> List<List<T>> partition(List<T> source, int size) {
        List<List<T>> result = new ArrayList<>();

        for (int i = 0; i < source.size(); i += size) {
            result.add(source.subList(
                    i,
                    Math.min(i + size, source.size())
            ));
        }

        return result;
    }

}
