package com.dingtalk.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class LuckySayUtils {

    private static final Logger log = LoggerFactory.getLogger(LuckySayUtils.class);

    private static final String DEFAULT_MESSAGE = "数据已保存，继续加油！";

    public static String lucky_say_random() {
        try {
            List<String> lines = Files.lines(Paths.get("吉祥话.md"))
                    .filter(line -> !line.trim().isEmpty())
                    .collect(Collectors.toList());
            if (lines.isEmpty()) {
                return DEFAULT_MESSAGE;
            }
            Random random = new Random();
            return lines.get(random.nextInt(lines.size()));
        } catch (IOException e) {
            log.error("读取吉祥话.md失败", e);
            return DEFAULT_MESSAGE;
        }
    }
}