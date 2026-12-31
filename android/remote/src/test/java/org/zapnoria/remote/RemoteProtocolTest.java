package org.zapnoria.remote;
import org.junit.Test;import static org.junit.Assert.*;import java.io.*;import java.net.*;
public class RemoteProtocolTest {
 @Test public void authenticationAndReplay() throws Exception {String key=RemoteProtocol.randomHex(),nonce=RemoteProtocol.randomHex(),mac=RemoteProtocol.sign(key,nonce,"UP","cmd");assertTrue(RemoteProtocol.verify(key,nonce,"UP","cmd",mac));assertFalse(RemoteProtocol.verify(key,RemoteProtocol.randomHex(),"UP","cmd",mac));assertFalse(RemoteProtocol.verify(key,nonce,"DOWN","cmd",mac));assertFalse(RemoteProtocol.verify(key,nonce,"UP","ack",mac));assertFalse(RemoteProtocol.verify(RemoteProtocol.randomHex(),nonce,"UP","cmd",mac));assertFalse(RemoteProtocol.validCommand("shell"));}
 @Test public void frameLimit() throws Exception {byte[] b=new byte[150];java.util.Arrays.fill(b,(byte)'A');try{RemoteProtocol.readLine(new ByteArrayInputStream(b));fail("unbounded frame");}catch(IOException expected){}}
 @Test public void roundTrip() throws Exception {String key=RemoteProtocol.randomHex();try(ServerSocket ss=new ServerSocket(0,1,InetAddress.getLoopbackAddress())){java.util.concurrent.FutureTask<Boolean> peer=new java.util.concurrent.FutureTask<>(()->{try(Socket s=ss.accept()){s.setSoTimeout(2200);String n=RemoteProtocol.randomHex();RemoteProtocol.writeLine(s.getOutputStream(),n);String[] f=RemoteProtocol.readLine(s.getInputStream()).split(" ");if(f.length!=2||!RemoteProtocol.verify(key,n,f[0],"cmd",f[1]))return false;RemoteProtocol.writeLine(s.getOutputStream(),RemoteProtocol.sign(key,n,f[0],"ack"));return "OK".equals(f[0]);}});Thread t=new Thread(peer);t.setDaemon(true);t.start();RemoteClient.send(InetAddress.getLoopbackAddress(),ss.getLocalPort(),key,"OK");assertTrue(peer.get(3,java.util.concurrent.TimeUnit.SECONDS));}}

 @Test public void qrPayloadAndRejection() throws Exception {
   String key=RemoteProtocol.randomHex(),payload=PairingCode.encode("192.168.1.42",key);
   PairingCode p=PairingCode.parse(payload);assertEquals("192.168.1.42",p.address.getHostAddress());assertEquals(key,p.secret);
   String[] invalid={"https://example.com",payload.replace("192.168.1.42","8.8.8.8"),payload.replace("192.168.1.42","127.0.0.1"),payload.replace("192.168.1.42","192.168.1.999"),payload.replace("38741","80"),payload.replace(":PAIR:1:",":PAIR:2:"),payload+"\n","ZAPNORIA:PAIR:1:host:38741:"+key};
   for(String bad:invalid){try{PairingCode.parse(bad);fail("invalid code accepted");}catch(IllegalArgumentException expected){}}
 }
 @Test public void realQrEncodeDecode() throws Exception {
   String[] keys={"0123456789abcdef0123456789abcdef","ffffffffffffffffffffffffffffffff","00000000000000000000000000000000",RemoteProtocol.randomHex()};
   for(String key:keys){
    String expected=PairingCode.encode("192.168.1.42",key);
    com.google.zxing.common.BitMatrix m=PairingQr.matrix(expected);
    int width=m.getWidth(),height=m.getHeight();int[] pixels=new int[width*height];
    for(int y=0;y<height;y++)for(int x=0;x<width;x++)pixels[y*width+x]=m.get(x,y)?0xff000000:0xffffffff;
    com.google.zxing.BinaryBitmap bitmap=new com.google.zxing.BinaryBitmap(new com.google.zxing.common.HybridBinarizer(new com.google.zxing.RGBLuminanceSource(width,height,pixels)));
    java.util.EnumMap<com.google.zxing.DecodeHintType,Object> hints=new java.util.EnumMap<>(com.google.zxing.DecodeHintType.class);
    hints.put(com.google.zxing.DecodeHintType.TRY_HARDER,Boolean.TRUE);
    String decoded=new com.google.zxing.qrcode.QRCodeReader().decode(bitmap,hints).getText();
    assertEquals(PairingQr.payload(expected),decoded);
    PairingCode pair=PairingCode.parse(decoded);assertEquals(key,pair.secret);assertEquals("192.168.1.42",pair.address.getHostAddress());
   }
 }
 
 @Test public void authenticatedCatalogAndCommands() throws Exception {
  String key=RemoteProtocol.randomHex(),nonce=RemoteProtocol.randomHex(),cmd="LIST_40",data="{\"name\":\"Radio Suisse\"}";
  String sealed=RemoteProtocol.sealCatalog(key,nonce,cmd,data);
  assertEquals(data,RemoteProtocol.openCatalog(key,nonce,cmd,sealed));assertFalse(sealed.contains("Radio"));
  assertTrue(RemoteProtocol.validCommand("NAV_SETTINGS"));assertTrue(RemoteProtocol.validCommand("TUNE_"+nonce+"_19999"));assertFalse(RemoteProtocol.validCommand("TUNE_0_3"));assertFalse(RemoteProtocol.validCommand("LIST_-1"));
  for(String bad:new String[]{sealed.substring(0,sealed.length()-2)+(sealed.endsWith("00")?"01":"00"),sealed.substring(0,sealed.length()-2)}){try{RemoteProtocol.openCatalog(key,nonce,cmd,bad);fail("tampered catalog");}catch(java.security.GeneralSecurityException expected){}}
  try{RemoteProtocol.openCatalog(key,RemoteProtocol.randomHex(),cmd,sealed);fail("replayed catalog");}catch(java.security.GeneralSecurityException expected){}
  try{RemoteProtocol.openCatalog(key,nonce,"LIST_0",sealed);fail("wrong page");}catch(java.security.GeneralSecurityException expected){}
 }

 @Test public void castPayloadAuthenticationAndLinkValidation() throws Exception {
  String key=RemoteProtocol.randomHex(),nonce=RemoteProtocol.randomHex(),link="https://example.com/video.m3u8?access=demo";
  assertTrue(CastLink.valid(link));assertFalse(CastLink.valid("file:///secret"));assertFalse(CastLink.valid("https://user:pass@example.com/a"));assertFalse(CastLink.valid("javascript:alert(1)"));
  String frame=RemoteProtocol.sealCatalog(key,nonce,"CAST_URL",link);
  assertEquals(link,RemoteProtocol.openCatalog(key,nonce,"CAST_URL",frame));
  try{RemoteProtocol.openCatalog(key,nonce,"LIST_0",frame);fail("Wrong action");}catch(java.security.GeneralSecurityException expected){}
  try{RemoteProtocol.openCatalog(key,RemoteProtocol.randomHex(),"CAST_URL",frame);fail("Replay");}catch(java.security.GeneralSecurityException expected){}
 }
 @Test public void libraryPayloadIsBoundToAction() throws Exception {String key=RemoteProtocol.randomHex(),nonce=RemoteProtocol.randomHex(),url="https://example.org/radio.mp3";assertTrue(CastLink.permanent(url));assertFalse(CastLink.permanent(url+"?token=temporary"));String sealed=RemoteProtocol.sealCatalog(key,nonce,"ADD_RADIO",url);assertEquals(url,RemoteProtocol.openCatalog(key,nonce,"ADD_RADIO",sealed));try{RemoteProtocol.openCatalog(key,nonce,"ADD_TV",sealed);fail("Wrong action");}catch(java.security.GeneralSecurityException expected){}}

 @Test public void screenLinkRequiresApprovalAndEncryptsKey() throws Exception {
  String secret="0123456789abcdef0123456789abcdef";PairingLink link=new PairingLink(secret);
  assertEquals("22222",PairingLink.locator(java.net.InetAddress.getByName("192.168.0.0")));
  java.security.KeyPairGenerator g=java.security.KeyPairGenerator.getInstance("EC");g.initialize(new java.security.spec.ECGenParameterSpec("secp256r1"));java.security.KeyPair kp=g.generateKeyPair();
  byte[] pub=kp.getPublic().getEncoded();String pubHex=hexForLink(pub),commit=hexForLink(java.security.MessageDigest.getInstance("SHA-256").digest(pub));link.open();String[] start=link.start(commit).split(" ");
  assertEquals("WAIT",link.reveal(start[0],pubHex));assertEquals("WAIT",link.status(start[0]));assertFalse(link.approve(start[0],"wrong"));assertTrue(link.approve(start[0],link.pendingCode()));
  java.security.PublicKey server=java.security.KeyFactory.getInstance("EC").generatePublic(new java.security.spec.X509EncodedKeySpec(bytesForLink(start[1])));javax.crypto.KeyAgreement a=javax.crypto.KeyAgreement.getInstance("ECDH");a.init(kp.getPrivate());a.doPhase(server,true);String transcript=start[0]+":"+commit+":"+start[1]+":"+pubHex+":"+hexForLink(a.generateSecret());byte[] key=java.util.Arrays.copyOf(java.security.MessageDigest.getInstance("SHA-256").digest(("ZAP-LINK-KEY-1:"+transcript).getBytes(java.nio.charset.StandardCharsets.US_ASCII)),16);byte[] frame=bytesForLink(link.status(start[0]));javax.crypto.Cipher cipher=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");cipher.init(javax.crypto.Cipher.DECRYPT_MODE,new javax.crypto.spec.SecretKeySpec(key,"AES"),new javax.crypto.spec.GCMParameterSpec(128,frame,0,12));cipher.updateAAD(("ZAP-LINK-1:"+start[0]).getBytes(java.nio.charset.StandardCharsets.US_ASCII));assertEquals(secret,new String(cipher.doFinal(frame,12,frame.length-12),java.nio.charset.StandardCharsets.US_ASCII));
 }
 private static String hexForLink(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(java.util.Locale.ROOT,"%02x",v&255));return s.toString();}
 private static byte[] bytesForLink(String s){byte[] b=new byte[s.length()/2];for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return b;}

 @Test public void castReceiptsBoundToRequestAndExpire() throws Exception {
  String id=RemoteProtocol.randomHex(),other=RemoteProtocol.randomHex(),key=RemoteProtocol.randomHex(),nonce=RemoteProtocol.randomHex();
  CastProgress p=new CastProgress();assertEquals("unknown",p.status(id,100));assertTrue(p.start(id,100));assertFalse(p.start(id,101));assertTrue(p.start(other,100));p.update(id,"loading",102);assertEquals("loading",p.status(id,102));assertEquals("pending",p.status(other,102));p.update(id,"frame",103);assertEquals("frame",p.status(id,103));p.update(other,"failed",104);p.update(other,"frame",105);assertEquals("failed",p.status(other,105));assertEquals("unknown",p.status(id,120104));
  String cmd="CAST_STATUS_"+id,frame=RemoteProtocol.sealCatalog(key,nonce,cmd,"frame");
  assertEquals("frame",RemoteProtocol.openCatalog(key,nonce,cmd,frame));assertTrue(RemoteProtocol.validCommand("CAST_START_"+id));assertFalse(RemoteProtocol.validCommand("CAST_STATUS_invalid"));
  try{RemoteProtocol.openCatalog(key,nonce,"CAST_STATUS_"+other,frame);fail("wrong request");}catch(java.security.GeneralSecurityException expected){}
 }
 @Test public void discoveryRejectsNonLocalEndpoints() throws Exception {
  assertTrue(ConnectDiscovery.validAddress(InetAddress.getByName("192.168.1.20"),PairingCode.PORT));
  assertFalse(ConnectDiscovery.validAddress(InetAddress.getByName("8.8.8.8"),PairingCode.PORT));
  assertFalse(ConnectDiscovery.validAddress(InetAddress.getByName("127.0.0.1"),PairingCode.PORT));
  assertFalse(ConnectDiscovery.validAddress(InetAddress.getByName("192.168.1.20"),80));
 }
 @Test public void activeCastReceiptSurvivesListenerReplacementButNotRevocation(){String id="0123456789abcdef0123456789abcdef",pending="abcdef0123456789abcdef0123456789";CastProgress shared=new CastProgress();assertTrue(shared.start(id,0));shared.update(id,"loading",1);shared.update(id,"frame",2);assertTrue(shared.start(pending,3));shared.retainActive(id,90000);shared.retainActive(pending,90000);assertEquals("frame",shared.status(id,130000));assertEquals("unknown",shared.status(pending,130000));assertFalse(shared.start(id,130001));shared.update(id,"cancelled",130002);shared.retainActive(id,200000);assertEquals("unknown",shared.status(id,250003));assertEquals("unknown",new CastProgress().status(id,130001));}
}
