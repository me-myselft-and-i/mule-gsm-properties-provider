/* (C)2024 */
package com.lambogenius.mule.extension.gsm.properties.provider.utils;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Base64;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SecretFileUtil {
    private static Logger LOGGER = LoggerFactory.getLogger(SecretFileUtil.class);

    public static void storeSecret(
            String fileName, String filePath, String secretValue, Optional<String> filePermission, boolean isFileEncoded)
            throws IOException {
        Base64.Decoder decoder = Base64.getDecoder();
        try {
            byte[] rawFile = isFileEncoded
                             ? decoder.decode(secretValue.getBytes())
                             : secretValue.getBytes();
            Path path = Paths.get((StringUtils.isNotEmpty(filePath)? (filePath + "/") : "")  + fileName);
            LOGGER.info("storing secret to file: " + path.toString());

            if (filePermission.isPresent())
                Files.write(
                        path,
                        rawFile,
                        (OpenOption)
                                PosixFilePermissions.asFileAttribute(
                                        PosixFilePermissions.fromString(filePermission.get())));
            else Files.write(path, rawFile);

        } catch (IOException e) {
            LOGGER.error("Error storing secret to file", e);
            throw e;
        }
    }
}
