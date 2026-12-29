package cloud.chenh.bacman.common.util;

import org.apache.shiro.crypto.hash.Md5Hash;

public class CryptoUtils {

    public static String encode(String str, String salt) {
        return new Md5Hash(str, salt).toBase64();
    }

}
