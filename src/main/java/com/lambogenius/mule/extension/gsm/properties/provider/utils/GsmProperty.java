package com.lambogenius.mule.extension.gsm.properties.provider.utils;


import java.security.InvalidParameterException;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

public class GsmProperty {

    private String key;
    private String version;
    private String filePath;
    private String fileName;
    private boolean isFile;
    private boolean isFileEncoded;

    public GsmProperty(
            String key, String version, boolean isFile, String filePath, String fileName, boolean isFileEncoded) {
        this.key = key;
        this.version = version;
        this.filePath = filePath;
        this.fileName = fileName;
        this.isFile = isFile;
        this.isFileEncoded = isFileEncoded;
    }

    private static final String FILE_PREFIX = "file://";
    private static final String PLAIN_FILE_PREFIX = "file-plain://";
    private static final String LATEST = "latest";

    /**
     * Parses the part of a property key after the {@code lg-gsm::} prefix.
     *
     * <ul>
     *   <li>{@code key}, {@code @@key}, {@code @latest@key}: latest version of {@code key}</li>
     *   <li>{@code @2@key} or {@code 2@key}: version 2 of {@code key}</li>
     *   <li>{@code file://path/name@<version spec>}: base64-encoded secret written to {@code path/name}</li>
     *   <li>{@code file-plain://path/name@<version spec>}: plain-text secret written to {@code path/name}</li>
     * </ul>
     */
    public static GsmProperty parse(String param) {
        String filePath = null;
        String fileName = null;
        boolean isItFile = false;
        boolean isFileEncoded = false;
        String spec = param;

        if (param.startsWith(FILE_PREFIX) || param.startsWith(PLAIN_FILE_PREFIX)) {
            isItFile = true;
            isFileEncoded = param.startsWith(FILE_PREFIX);
            String rest = param.substring(isFileEncoded ? FILE_PREFIX.length() : PLAIN_FILE_PREFIX.length());
            int separator = rest.indexOf('@');
            if (separator < 0) {
                throw new InvalidParameterException("Expression (" + param + ") is invalid: expected <file>@<version>@<secret>.");
            }
            String filePathAndName = rest.substring(0, separator);
            int lastSlash = filePathAndName.lastIndexOf('/');
            filePath = lastSlash >= 0 ? filePathAndName.substring(0, lastSlash) : "";
            fileName = lastSlash >= 0 ? filePathAndName.substring(lastSlash + 1) : filePathAndName;
            spec = rest.substring(separator + 1);
        }

        // spec is one of: "key", "@key", "@version@key" or "version@key"
        if (spec.startsWith("@")) {
            spec = spec.substring(1);
        }
        String secretVersion = LATEST;
        String secretKey = spec;
        int at = spec.indexOf('@');
        if (at >= 0) {
            secretVersion = StringUtils.isBlank(spec.substring(0, at)) ? LATEST : spec.substring(0, at);
            secretKey = spec.substring(at + 1);
        }
        if (StringUtils.isBlank(secretKey) || secretKey.contains("@")) {
            throw new InvalidParameterException("Expression (" + param + ") is invalid: missing or malformed secret name.");
        }

        return new GsmProperty(secretKey, secretVersion, isItFile, filePath, fileName, isFileEncoded);
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public boolean isFile() {
        return isFile;
    }

    public void setFile(boolean file) {
        isFile = file;
    }

    public boolean isFileEncoded() {
        return isFileEncoded;
    }

    public void setFileEncoded(boolean fileEncoded) {
        isFileEncoded = fileEncoded;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        GsmProperty that = (GsmProperty) o;
        return isFile == that.isFile && isFileEncoded == that.isFileEncoded && Objects.equals(key, that.key) && Objects.equals(
            version, that.version) && Objects.equals(filePath, that.filePath) && Objects.equals(fileName, that.fileName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, version, filePath, fileName, isFile, isFileEncoded);
    }

    @Override
    public String toString() {
        return "GsmProperty{"
                + "key='"
                + key
                + '\''
                + ", version='"
                + version
                + '\''
                + ", filePath='"
                + filePath
                + '\''
                + ", fileName='"
                + fileName
                + '\''
                + ", isFile="
                + isFile
                + '}';
    }
}
