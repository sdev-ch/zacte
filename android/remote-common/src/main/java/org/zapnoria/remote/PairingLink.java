/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import java.net.*;
import java.security.*;
import java.security.spec.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Local screen locator plus user-verified ephemeral P-256 handshake. Not a PIN password. */
public final class PairingLink {
 private static final String ALPHABET="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
 private static final SecureRandom RNG=new SecureRandom();
 private final String secret;
 private long until,deadline;private int attempts;private boolean opened;
 private String id,commit,serverPub,code,encrypted;private KeyPair pair;private byte[] aes;
 public PairingLink(String secret){if(!RemoteProtocol.validSecret(secret))throw new IllegalArgumentException("secret");this.secret=secret;}
 private static long now(){return System.nanoTime()/1000000L;}
 public static String locator(InetAddress address){
  if(!(address instanceof Inet4Address)||!address.isSiteLocalAddress())throw new IllegalArgumentException("LAN");
  byte[] b=address.getAddress();int a=b[0]&255,c=b[1]&255,d=b[2]&255,e=b[3]&255;
  int n=a==192?d*256+e:a==172?65536+(c-16)*65536+d*256+e:1114112+c*65536+d*256+e;
  char[] out=new char[5];for(int i=4;i>=0;i--){out[i]=ALPHABET.charAt(n&31);n>>>=5;}return new String(out);
 }
 private void reset(){id=commit=serverPub=code=encrypted=null;pair=null;if(aes!=null)java.util.Arrays.fill(aes,(byte)0);aes=null;deadline=0;}
 public synchronized void open(){reset();opened=true;until=now()+90000;attempts=0;}
 public synchronized void close(){opened=false;if(encrypted==null)reset();}
 private boolean active(){return opened&&now()<until;}
 private boolean pending(){return id!=null&&now()<deadline;}
 public synchronized String pendingId(){return active()&&pending()&&encrypted==null&&code!=null?id:null;}
 public synchronized String pendingCode(){return pendingId()==null?null:code;}
 public synchronized String start(String commitment)throws Exception{
  if(!active()||attempts>=3||pending()||!commitment.matches("[0-9a-f]{64}"))throw new GeneralSecurityException("unavailable");
  reset();attempts++;commit=commitment;id=RemoteProtocol.randomHex();
  KeyPairGenerator g=KeyPairGenerator.getInstance("EC");g.initialize(new ECGenParameterSpec("secp256r1"),RNG);pair=g.generateKeyPair();serverPub=hex(pair.getPublic().getEncoded());deadline=Math.min(until,now()+60000);
  return id+" "+serverPub;
 }
 public synchronized String reveal(String requestId,String clientPub)throws Exception{
  if(!active()||!pending()||!id.equals(requestId)||code!=null||clientPub.length()<160||clientPub.length()>240||!clientPub.matches("[0-9a-f]+"))throw new GeneralSecurityException("unavailable");
  byte[] encoded=bytes(clientPub);if(!MessageDigest.isEqual(bytes(commit),hash(encoded))){reset();throw new GeneralSecurityException("commitment");}
  PublicKey pk=KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(encoded));KeyAgreement agreement=KeyAgreement.getInstance("ECDH");agreement.init(pair.getPrivate());agreement.doPhase(pk,true);
  byte[] shared=agreement.generateSecret();String transcript=id+":"+commit+":"+serverPub+":"+clientPub+":"+hex(shared);java.util.Arrays.fill(shared,(byte)0);pair=null;
  aes=java.util.Arrays.copyOf(hash(("ZAP-LINK-KEY-1:"+transcript).getBytes(StandardCharsets.US_ASCII)),16);
  byte[] s=hash(("ZAP-LINK-SAS-1:"+transcript).getBytes(StandardCharsets.US_ASCII));long n=((s[0]&255L)<<24)|((s[1]&255L)<<16)|((s[2]&255L)<<8)|(s[3]&255L);
  code=String.format(Locale.ROOT,"%06d",n%1000000);return "WAIT";
 }
 public synchronized boolean approve(String expectedId,String expectedCode)throws Exception{
  if(!active()||!pending()||encrypted!=null||code==null||!id.equals(expectedId)||!code.equals(expectedCode))return false;
  byte[] iv=new byte[12];RNG.nextBytes(iv);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(aes,"AES"),new GCMParameterSpec(128,iv));cipher.updateAAD(("ZAP-LINK-1:"+id).getBytes(StandardCharsets.US_ASCII));
  encrypted=hex(iv)+hex(cipher.doFinal(secret.getBytes(StandardCharsets.US_ASCII)));java.util.Arrays.fill(aes,(byte)0);aes=null;return true;
 }
 public synchronized void reject(String expectedId){if(id!=null&&id.equals(expectedId)&&encrypted==null)reset();}
 public synchronized String status(String requestId){if(!pending()||!id.equals(requestId))return "EXPIRED";return encrypted==null?"WAIT":encrypted;}
 private static byte[] hash(byte[] v)throws Exception{return MessageDigest.getInstance("SHA-256").digest(v);}
 private static String hex(byte[] v){StringBuilder b=new StringBuilder(v.length*2);for(byte x:v)b.append(String.format(Locale.ROOT,"%02x",x&255));return b.toString();}
 private static byte[] bytes(String v){if(v.length()%2!=0)throw new IllegalArgumentException("hex");byte[] b=new byte[v.length()/2];for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(v.substring(i*2,i*2+2),16);return b;}
}
