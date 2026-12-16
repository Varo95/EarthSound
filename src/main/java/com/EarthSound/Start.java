package com.EarthSound;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Start {
    static void main(final String[] args) {
        final List<String> listedArgs = new CopyOnWriteArrayList<>(Arrays.stream(args).toList());
        if(!listedArgs.contains("--enable-native-access=")){
            listedArgs.add("--enable-native-access=javafx.graphics,javafx.media");
        }
        App.main(listedArgs.toArray(String[]::new));
    }
}