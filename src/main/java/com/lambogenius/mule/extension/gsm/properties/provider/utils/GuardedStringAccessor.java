// package com.lambogenius.mule.extension.gsm.properties.provider.utils;
//
// import org.identityconnectors.common.security.GuardedString;
//
// import java.nio.charset.StandardCharsets;
//
// public class GuardedStringAccessor implements GuardedString.Accessor {
//    private byte[] _decryptedBytes;
//
//    @Override
//    public void access(char[] charBuf) {
//        this.setBytes(charBuf);
//    }
//
//    public char[] getChars() {
//        return new String(_decryptedBytes, StandardCharsets.UTF_8).toCharArray();
//    }
//
//    public byte[] getBytes() {
//        return _decryptedBytes;
//    }
//
//    private void setBytes(char[] chars) {
//        if (chars == null) return;
//        int iLen = chars.length;
//        _decryptedBytes = new byte[iLen];
//        for (int p = 0; p < iLen; p++) _decryptedBytes[p] = (byte) (chars[p]);
//        return;
//    }
// }
