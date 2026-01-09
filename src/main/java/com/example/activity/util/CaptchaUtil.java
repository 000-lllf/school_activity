package com.example.activity.util;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class CaptchaUtil {
    /**
     * 验证码字符集
     */
    private static final char[] CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    //验证码长度
    private static final int CODE_LENGTH = 4;
    //图片宽度
    private static final int WIDTH = 120;
    //图片高度
    private static final int HEIGHT = 40;
    //干扰线数量
    private static final int LINE_COUNT = 10;

    /**
     * 生成验证码和图片
     */
    public static Captcha generateCaptcha(){
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setFont(new Font("Arial", Font.BOLD, 30));

        //生成验证码
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            char c =  CHARS[random.nextInt(CHARS.length)];
            code.append(c);

            //绘制字符
            g.setColor(new Color(random.nextInt(150),random.nextInt(150),random.nextInt(150)));
            g.drawString(String.valueOf(c),20 + i * 20,30);
        }

        //绘制干扰线
        for (int i = 0; i < LINE_COUNT; i++) {
            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);
            g.setColor(new Color(random.nextInt(200),random.nextInt(200),random.nextInt(200)));
            g.drawLine(x1, y1, x2, y2);
        }
        g.dispose();

        return new Captcha(code.toString(),image);
    }

    /**
     * 验证码封装
     */
    public static class Captcha {
        private String code;
        private BufferedImage image;

        public Captcha(String code,BufferedImage image) {
            this.code = code;
            this.image = image;
        }

        public String getCode() {
            return code;
        }

        public BufferedImage getImage() {
            return image;
        }
    }
}
