/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import org.zapnoria.remote.PairingCode;
public final class BrowserCastLanTest {
 public static void main(String[] args)throws Exception{
  PairingCode target=PairingCode.parse(new java.io.BufferedReader(new java.io.InputStreamReader(System.in)).readLine());
  String state=BrowserCast.run(BrowserCast.receiver(target),args.length==1?args[0]:"https://media.example.test/reference.mp4",()->false,s->System.out.println("STATE "+s),()->Thread.sleep(100));
  if(!"playing".equals(state))throw new AssertionError("Expected controlled receipt: "+state);
  System.out.println("PASS: real Java client authenticated tracked receipt");
 }
}
