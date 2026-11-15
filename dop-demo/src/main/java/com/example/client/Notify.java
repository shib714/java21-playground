package com.example.client;

import java.util.logging.Logger;

public class Notify {

    protected static final Logger log = Logger.getLogger(Notify.class.getName());

    public static void message(String details) {
        log.info(() -> "... notify ... " + details);
    }
}
