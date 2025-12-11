package io.github.plaguewzk.qfnuleaver.util;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;

import java.util.Random;

/**
 * Created on 2025/12/6 22:50
 *
 * @author PlagueWZK
 */

@SuppressWarnings("SpellCheckingInspection")
public class IdGenerator {
    private static final char[] ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz".toCharArray();

    public static String generateId(int length) {
        return NanoIdUtils.randomNanoId(new Random(), ALPHABET, length);
    }
}
