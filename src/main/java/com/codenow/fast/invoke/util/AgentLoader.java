package com.codenow.fast.invoke.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class AgentLoader {

    private static final Logger log = LoggerFactory.getLogger(AgentLoader.class);

    private static final String AGENT_JAR_NAME = "invoker-agent-1.0.2.jar";

    /**
     * 加载agent
     *
     * @return agent绝对路径
     */
    public static String initAgentFile(boolean refresh) {
        // 获取用户目录
        String userHomeDir = System.getProperty("user.home");
        // 构建目标目录路径
        File targetDir = new File(userHomeDir, ".fast-invoker");
        // 如果目标目录不存在，则创建它
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            // logger.info("Failed to create target directory: " + targetDir.getAbsolutePath());
            return null;
        }

        // 构建目标文件路径
        File targetFile = new File(targetDir, AGENT_JAR_NAME);
        // 检查目标文件是否已经存在
        if (!refresh && targetFile.exists()) {
            return targetFile.getAbsolutePath();
        }

        // 获取资源文件的输入流
        InputStream resourceInputStream = AgentLoader.class.getResourceAsStream("/lib/" + AGENT_JAR_NAME);
        if (resourceInputStream == null) {
            log.info("Resource not found: /lib/{}",AGENT_JAR_NAME);
            return null;
        }

        // 复制文件
        try (BufferedInputStream bis = new BufferedInputStream(resourceInputStream);
                BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(targetFile))) {
            byte[] buffer = new byte[1024];
            int length;
            // 读取输入流并写入输出流
            while ((length = bis.read(buffer)) > 0) {
                bos.write(buffer, 0, length);
            }
            log.info("File copied successfully to: {}",targetFile.getAbsolutePath());
            return targetFile.getAbsolutePath();
        } catch (IOException e) {
            log.warn("agent load field.", e);
            return null;
        }
    }

}