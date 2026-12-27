/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.util.EnumMap;
import java.util.Locale;

/** One encoder for the on-screen pairing QR and its regression tests. */
public final class PairingQr {
 private PairingQr(){}
 public static String payload(String raw){
  PairingCode.parse(raw);
  // Uppercase hex permits compact QR alphanumeric mode without changing the secret.
  return raw.toUpperCase(Locale.ROOT);
 }
 public static BitMatrix matrix(String raw)throws WriterException{
  EnumMap<EncodeHintType,Object> hints=new EnumMap<>(EncodeHintType.class);
  hints.put(EncodeHintType.MARGIN,4);
  hints.put(EncodeHintType.ERROR_CORRECTION,ErrorCorrectionLevel.M);
  return new QRCodeWriter().encode(payload(raw),BarcodeFormat.QR_CODE,512,512,hints);
 }
}
