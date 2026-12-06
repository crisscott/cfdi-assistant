package dev.crisscott.cfdi.fixtures;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * A test CSD (certificado de sello digital) published by the SAT for testing. Never a real one.
 *
 * <p>The SAT publishes these files with the password {@value #PASSWORD} in its "Certificados de
 * prueba" package; see {@code NOTICE}.
 */
public final class TestCsd {

  static final String PASSWORD = "12345678a";

  /** OID 1.2.840.113549.3.7. Declared before the CSDs below: their loading uses it. */
  private static final byte[] DES_EDE3_CBC_OID = {
    0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x03, 0x07
  };

  /** Escuela Kemper Urgate, persona moral, régimen 601. Valid from 2023-05-18 to 2027-05-18. */
  public static final TestCsd EKU9003173C9 = load("EKU9003173C9");

  private final X509Certificate certificate;
  private final PrivateKey privateKey;

  private TestCsd(X509Certificate certificate, PrivateKey privateKey) {
    this.certificate = certificate;
    this.privateKey = privateKey;
  }

  public X509Certificate certificate() {
    return certificate;
  }

  /** The 20-digit {@code NoCertificado}: the certificate serial number, read as ASCII digits. */
  public String noCertificado() {
    byte[] serial = certificate.getSerialNumber().toByteArray();
    int start = serial.length > 0 && serial[0] == 0 ? 1 : 0;
    return new String(serial, start, serial.length - start, StandardCharsets.US_ASCII);
  }

  /** The DER certificate in base64, as it goes in the {@code Certificado} attribute. */
  public String certificadoBase64() {
    try {
      return Base64.getEncoder().encodeToString(certificate.getEncoded());
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  /** {@code Sello}: SHA256withRSA over the cadena original (UTF-8), in base64. */
  public String sign(String cadenaOriginal) {
    try {
      Signature signature = Signature.getInstance("SHA256withRSA");
      signature.initSign(privateKey);
      signature.update(cadenaOriginal.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(signature.sign());
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  private static TestCsd load(String rfc) {
    try {
      X509Certificate certificate =
          (X509Certificate)
              CertificateFactory.getInstance("X.509")
                  .generateCertificate(new java.io.ByteArrayInputStream(read(rfc + ".cer")));
      return new TestCsd(certificate, decrypt(read(rfc + ".key")));
    } catch (GeneralSecurityException | IOException | RuntimeException e) {
      throw new IllegalStateException("Cannot load test CSD " + rfc, e);
    }
  }

  /**
   * Decrypts the SAT test key: PKCS#8 encrypted with PBES2, PBKDF2 (HMAC-SHA1) and DES-EDE3-CBC.
   * The JDK's {@code EncryptedPrivateKeyInfo} only parses PBES2 with AES, so the few DER fields
   * needed are read here.
   */
  private static PrivateKey decrypt(byte[] encrypted) throws GeneralSecurityException {
    Der top = Der.read(encrypted, 0);
    Der algorithm = top.child(0);
    byte[] ciphertext = top.child(1).value();
    Der params = algorithm.child(1);
    Der kdfParams = params.child(0).child(1);
    byte[] salt = kdfParams.child(0).value();
    int iterations = new java.math.BigInteger(kdfParams.child(1).value()).intValueExact();
    Der encryption = params.child(1);
    if (!java.util.Arrays.equals(encryption.child(0).value(), DES_EDE3_CBC_OID)) {
      throw new GeneralSecurityException("Unexpected cipher in the test key");
    }
    byte[] iv = encryption.child(1).value();

    SecretKeyFactory kdf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
    byte[] keyBytes =
        kdf.generateSecret(new PBEKeySpec(PASSWORD.toCharArray(), salt, iterations, 24 * 8))
            .getEncoded();
    Cipher cipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
    cipher.init(
        Cipher.DECRYPT_MODE,
        new javax.crypto.spec.SecretKeySpec(keyBytes, "DESede"),
        new javax.crypto.spec.IvParameterSpec(iv));
    return KeyFactory.getInstance("RSA")
        .generatePrivate(new PKCS8EncodedKeySpec(cipher.doFinal(ciphertext)));
  }

  /** Minimal DER reader: enough to walk the SEQUENCEs of an encrypted PKCS#8 key. */
  private record Der(byte[] data, int valueStart, int valueLength, int end) {

    static Der read(byte[] data, int offset) {
      int pos = offset + 1; // tag
      int length = data[pos++] & 0xff;
      if (length > 0x7f) {
        int bytes = length & 0x7f;
        length = 0;
        for (int i = 0; i < bytes; i++) {
          length = (length << 8) | (data[pos++] & 0xff);
        }
      }
      return new Der(data, pos, length, pos + length);
    }

    Der child(int index) {
      Der current = read(data, valueStart);
      for (int i = 0; i < index; i++) {
        current = read(data, current.end);
      }
      if (current.end > end) {
        throw new IllegalArgumentException("Malformed DER");
      }
      return current;
    }

    byte[] value() {
      return java.util.Arrays.copyOfRange(data, valueStart, end);
    }
  }

  private static byte[] read(String name) throws IOException {
    try (InputStream in = TestCsd.class.getResourceAsStream("csd/" + name)) {
      if (in == null) {
        throw new UncheckedIOException(new IOException("Missing test resource csd/" + name));
      }
      return in.readAllBytes();
    }
  }

  @Override
  public String toString() {
    return "TestCsd[" + noCertificado() + "]";
  }
}
