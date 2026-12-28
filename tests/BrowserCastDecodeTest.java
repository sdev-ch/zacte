/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import org.zapnoria.remote.PairingCode;
public final class BrowserCastDecodeTest {
 public static void main(String[] args)throws Exception{
  PairingCode target=PairingCode.parse(new java.io.BufferedReader(new java.io.InputStreamReader(System.in)).readLine());
  if(args.length!=1||!java.util.Set.of("https://receiver.test/demo/aurora.webm","https://receiver.test/fixture/hls/list.m3u8","https://receiver.test/fixture/dash/list.mpd").contains(args[0]))throw new IllegalArgumentException("Controlled fixture only");
  String state=BrowserCast.run(BrowserCast.receiver(target),args[0],()->false,s->System.out.println("STATE "+s),()->Thread.sleep(900));
  if(!"frame".equals(state)&&!"playing".equals(state))throw new AssertionError("Receiver did not confirm decoding: "+state);
  System.out.println("FINAL "+state);
 }
}
