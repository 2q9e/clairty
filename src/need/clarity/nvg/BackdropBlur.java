package need.clarity.nvg;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL33C;
import need.clarity.util.OpaqueControlFlow;

public final class BackdropBlur {
   private static final String VERT = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
   private static final String FRAG_DOWN = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
   private static final String FRAG_BLUR = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
   private static final int DOWNSCALE = 4;
   private static boolean failed;
   private static int progDown;
   private static int progBlur;
   private static int vao;
   private static int sampler;
   private static int uDownTex;
   private static int uBlurTex;
   private static int uBlurDir;
   private static final int[] fbo = new int[2];
   private static final int[] tex = new int[2];
   private static int bw;
   private static int bh;
   private static int resultTex;

   private BackdropBlur() {
   }

   public static int textureId() {
      return resultTex;
   }

   public static int width() {
      return bw;
   }

   public static int height() {
      return bh;
   }

   public static void invalidate() {
      resultTex = 0;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static int capture(int var0, int var1, int var2, int var3) {
      int var134 = 646624334;
      var134 = 183550219;
      resultTex = 0;
      if (!failed) {
         var134 = 926078806;
         if (var0 != 0) {
            var134 = 88710885;
            if (var1 > 0) {
               var134 = 1532141045;
               if (var2 > 0) {
                  var134 = 466312270;

                  label111: {
                     try {
                        if (!init()) {
                           var134 = 91947549;
                           var134 = 774603597;
                           return 0;
                        }
                     } catch (Throwable var138) {
                        var134 = 889024049;
                        break label111;
                     }

                     var134 = 47431677;

                     try {
                        int var66 = var1 / 4;
                        int var10000 = Math.max(1, var66);
                        int var103 = var2 / 4;
                        if (!ensureTargets(var10000, Math.max(1, var103))) {
                           var134 = 894933043;
                           var134 = 969196369;
                           return 0;
                        }
                     } catch (Throwable var139) {
                        var134 = 889024049;
                        break label111;
                     }

                     var134 = 548518807;

                     label86: {
                        label85: {
                           label119: {
                              label82: {
                                 int var9;
                                 int var10;
                                 int var131;
                                 try {
                                    GL33C.glActiveTexture(33984);
                                    var131 = GL33C.glGetInteger(32873);
                                    GL33C.glDisable(3042);
                                    GL33C.glDisable(2929);
                                    GL33C.glDisable(2884);
                                    GL33C.glDisable(3089);
                                    GL33C.glDisable(2960);
                                    GL33C.glColorMask(true, true, true, true);
                                    GL33C.glBindVertexArray(vao);
                                    int var70 = sampler;
                                    GL33C.glBindSampler(0, var70);
                                    int var72 = fbo[0];
                                    GL33C.glBindFramebuffer(36160, var72);
                                    int var106 = bw;
                                    int var126 = bh;
                                    GL33C.glViewport(0, 0, var106, var126);
                                    GL33C.glUseProgram(progDown);
                                    GL33C.glUniform1i(uDownTex, 0);
                                    float var76 = 1.0F / var1;
                                    float var110 = 1.0F / var2;
                                    GL33C.glUniform2f(0, var76, var110);
                                    GL33C.glBindTexture(3553, var0);
                                    GL33C.glDrawArrays(4, 0, 3);
                                    int var80 = Math.min(4, var3);
                                    var9 = Math.max(1, var80);
                                    GL33C.glUseProgram(progBlur);
                                    GL33C.glUniform1i(uBlurTex, 0);
                                    var10 = 0;
                                    var134 = 1615491403;
                                 } catch (Throwable var136) {
                                    switch (OpaqueControlFlow.transformStateKey(var134)) {
                                       case -1663897806:
                                          break label119;
                                       case 39029339:
                                          break label86;
                                       case 93183161:
                                          break label82;
                                       case 1846063648:
                                          break label85;
                                       default:
                                          return 0;
                                    }
                                 }

                                 label81:
                                 while (true) {
                                    label112: {
                                       try {
                                          if (var10 < var9) {
                                             var134 = 230757956;
                                             float var11 = 1.0F + var10 * 0.9F;
                                             int var87 = fbo[1];
                                             GL33C.glBindFramebuffer(36160, var87);
                                             int var89 = tex[0];
                                             GL33C.glBindTexture(3553, var89);
                                             GL33C.glUniform2f(uBlurDir, var11 / bw, 0.0F);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             int var94 = fbo[0];
                                             GL33C.glBindFramebuffer(36160, var94);
                                             int var96 = tex[1];
                                             GL33C.glBindTexture(3553, var96);
                                             GL33C.glUniform2f(uBlurDir, 0.0F, var11 / bh);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             var10++;
                                             break label112;
                                          }
                                       } catch (Throwable var137) {
                                          switch (OpaqueControlFlow.transformStateKey(var134)) {
                                             case -1663897806:
                                                break label119;
                                             case 39029339:
                                                break label86;
                                             case 93183161:
                                                break label81;
                                             case 1846063648:
                                                break label85;
                                             default:
                                                return 0;
                                          }
                                       }

                                       var134 = 1402625510;

                                       try {
                                          GL33C.glBindTexture(3553, var131);
                                          GL33C.glBindSampler(0, 0);
                                          resultTex = tex[0];
                                          int var64 = resultTex;
                                          var134 = 1737441333;
                                          return var64;
                                       } catch (Throwable var135) {
                                          switch (OpaqueControlFlow.transformStateKey(var134)) {
                                             case -1663897806:
                                                break label119;
                                             case 39029339:
                                                break label86;
                                             case 93183161:
                                                break label81;
                                             case 1846063648:
                                                break label85;
                                             default:
                                                return 0;
                                          }
                                       }
                                    }

                                    var134 = 1712657644;
                                    var134 = 497826758;
                                    var134 = 1615491403;
                                 }
                              }

                              var134 = 340579750 ^ var134;
                              break label111;
                           }

                           var134 = 1734816727 ^ var134;
                           break label111;
                        }

                        var134 = 960264309 ^ var134;
                        break label111;
                     }

                     var134 = ionhxngxyxkqczre(var134, 1421287290);
                  }

                  failed = (byte)(889024048 ^ var134) != 0;
                  resultTex = (byte)(889024049 ^ var134);
                  return (byte)(889024049 ^ var134);
               }

               var134 = 655016319;
            } else {
               var134 = 655016319;
            }
         } else {
            var134 = 655016319;
         }
      } else {
         var134 = 655016319;
      }

      return 0;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static void dispose() {
      int var37 = 968693107;
      var37 = 660093819;
      resultTex = 0;
      var37 = 70285360;

      label353: {
         label331: {
            label324: {
               label323: {
                  label322: {
                     label321: {
                        label320: {
                           label319: {
                              label318: {
                                 label317: {
                                    label316: {
                                       label315: {
                                          label314: {
                                             label313: {
                                                label312: {
                                                   label311: {
                                                      label310: {
                                                         label332: {
                                                            int var3 = 0;
                                                            try {
                                                               var37 = 149961407;
                                                            } catch (Throwable var43) {
                                                               switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                  case -1687195543:
                                                                     break label332;
                                                                  case -1605583373:
                                                                     break label319;
                                                                  case -1521296309:
                                                                     break label311;
                                                                  case -950993646:
                                                                     break label316;
                                                                  case -599822480:
                                                                     break label318;
                                                                  case -570434487:
                                                                     break label315;
                                                                  case -508266080:
                                                                     break label310;
                                                                  case -106503167:
                                                                     break label312;
                                                                  case 338776616:
                                                                     break label313;
                                                                  case 366780769:
                                                                     break label320;
                                                                  case 562282880:
                                                                     break label314;
                                                                  case 569776042:
                                                                     break label322;
                                                                  case 911185730:
                                                                     break label317;
                                                                  case 1199691256:
                                                                     break label323;
                                                                  case 1489594858:
                                                                     break label321;
                                                                  default:
                                                                     break;
                                                               }
                                                            }

                                                            while (true) {
                                                               label305: {
                                                                  try {
                                                                     if (var3 >= 2) {
                                                                        break;
                                                                     }

                                                                     var37 = 862842381;
                                                                     if (fbo[var3] != 0) {
                                                                        var37 = 1187640040;
                                                                        GL33C.glDeleteFramebuffers(fbo[var3]);
                                                                        var37 = 461893102;
                                                                        break label305;
                                                                     }
                                                                  } catch (Throwable var45) {
                                                                     switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                        case -1687195543:
                                                                           break label332;
                                                                        case -1605583373:
                                                                           break label319;
                                                                        case -1521296309:
                                                                           break label311;
                                                                        case -950993646:
                                                                           break label316;
                                                                        case -599822480:
                                                                           break label318;
                                                                        case -570434487:
                                                                           break label315;
                                                                        case -508266080:
                                                                           break label310;
                                                                        case -106503167:
                                                                           break label312;
                                                                        case 338776616:
                                                                           break label313;
                                                                        case 366780769:
                                                                           break label320;
                                                                        case 562282880:
                                                                           break label314;
                                                                        case 569776042:
                                                                           break label322;
                                                                        case 911185730:
                                                                           break label317;
                                                                        case 1199691256:
                                                                           break label323;
                                                                        case 1489594858:
                                                                           break label321;
                                                                        default:
                                                                           break;
                                                                     }
                                                                  }

                                                                  var37 = 461893102;
                                                               }

                                                               label295: {
                                                                  try {
                                                                     if (tex[var3] != 0) {
                                                                        var37 = 473337652;
                                                                        GL33C.glDeleteTextures(tex[var3]);
                                                                        var37 = 1957321609;
                                                                        break label295;
                                                                     }
                                                                  } catch (Throwable var44) {
                                                                     switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                        case -1687195543:
                                                                           break label332;
                                                                        case -1605583373:
                                                                           break label319;
                                                                        case -1521296309:
                                                                           break label311;
                                                                        case -950993646:
                                                                           break label316;
                                                                        case -599822480:
                                                                           break label318;
                                                                        case -570434487:
                                                                           break label315;
                                                                        case -508266080:
                                                                           break label310;
                                                                        case -106503167:
                                                                           break label312;
                                                                        case 338776616:
                                                                           break label313;
                                                                        case 366780769:
                                                                           break label320;
                                                                        case 562282880:
                                                                           break label314;
                                                                        case 569776042:
                                                                           break label322;
                                                                        case 911185730:
                                                                           break label317;
                                                                        case 1199691256:
                                                                           break label323;
                                                                        case 1489594858:
                                                                           break label321;
                                                                        default:
                                                                           break;
                                                                     }
                                                                  }

                                                                  var37 = 1957321609;
                                                               }

                                                               try {
                                                                  fbo[var3] = 0;
                                                                  tex[var3] = 0;
                                                                  var3++;
                                                               } catch (Throwable var42) {
                                                                  switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                     case -1687195543:
                                                                        break label332;
                                                                     case -1605583373:
                                                                        break label319;
                                                                     case -1521296309:
                                                                        break label311;
                                                                     case -950993646:
                                                                        break label316;
                                                                     case -599822480:
                                                                        break label318;
                                                                     case -570434487:
                                                                        break label315;
                                                                     case -508266080:
                                                                        break label310;
                                                                     case -106503167:
                                                                        break label312;
                                                                     case 338776616:
                                                                        break label313;
                                                                     case 366780769:
                                                                        break label320;
                                                                     case 562282880:
                                                                        break label314;
                                                                     case 569776042:
                                                                        break label322;
                                                                     case 911185730:
                                                                        break label317;
                                                                     case 1199691256:
                                                                        break label323;
                                                                     case 1489594858:
                                                                        break label321;
                                                                     default:
                                                                        break;
                                                                  }
                                                               }

                                                               var37 = 315957435;
                                                               var37 = 2111482262;
                                                               var37 = 149961407;
                                                            }

                                                            var37 = 1259941181;

                                                            label282: {
                                                               try {
                                                                  if (progDown != 0) {
                                                                     var37 = 1491738530;
                                                                     GL33C.glDeleteProgram(progDown);
                                                                     var37 = 1002437513;
                                                                     break label282;
                                                                  }
                                                               } catch (Throwable var41) {
                                                                  switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                     case -1687195543:
                                                                        break label332;
                                                                     case -1605583373:
                                                                        break label319;
                                                                     case -1521296309:
                                                                        break label311;
                                                                     case -950993646:
                                                                        break label316;
                                                                     case -599822480:
                                                                        break label318;
                                                                     case -570434487:
                                                                        break label315;
                                                                     case -508266080:
                                                                        break label310;
                                                                     case -106503167:
                                                                        break label312;
                                                                     case 338776616:
                                                                        break label313;
                                                                     case 366780769:
                                                                        break label320;
                                                                     case 562282880:
                                                                        break label314;
                                                                     case 569776042:
                                                                        break label322;
                                                                     case 911185730:
                                                                        break label317;
                                                                     case 1199691256:
                                                                        break label323;
                                                                     case 1489594858:
                                                                        break label321;
                                                                     default:
                                                                        break;
                                                                  }
                                                               }

                                                               var37 = 1002437513;
                                                            }

                                                            label274: {
                                                               try {
                                                                  if (progBlur != 0) {
                                                                     var37 = 1060428928;
                                                                     GL33C.glDeleteProgram(progBlur);
                                                                     var37 = 1144963829;
                                                                     break label274;
                                                                  }
                                                               } catch (Throwable var40) {
                                                                  switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                     case -1687195543:
                                                                        break label332;
                                                                     case -1605583373:
                                                                        break label319;
                                                                     case -1521296309:
                                                                        break label311;
                                                                     case -950993646:
                                                                        break label316;
                                                                     case -599822480:
                                                                        break label318;
                                                                     case -570434487:
                                                                        break label315;
                                                                     case -508266080:
                                                                        break label310;
                                                                     case -106503167:
                                                                        break label312;
                                                                     case 338776616:
                                                                        break label313;
                                                                     case 366780769:
                                                                        break label320;
                                                                     case 562282880:
                                                                        break label314;
                                                                     case 569776042:
                                                                        break label322;
                                                                     case 911185730:
                                                                        break label317;
                                                                     case 1199691256:
                                                                        break label323;
                                                                     case 1489594858:
                                                                        break label321;
                                                                     default:
                                                                        break;
                                                                  }
                                                               }

                                                               var37 = 1144963829;
                                                            }

                                                            label266: {
                                                               try {
                                                                  if (vao != 0) {
                                                                     var37 = 1946785726;
                                                                     GL33C.glDeleteVertexArrays(vao);
                                                                     var37 = 582718508;
                                                                     break label266;
                                                                  }
                                                               } catch (Throwable var39) {
                                                                  switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                     case -1687195543:
                                                                        break label332;
                                                                     case -1605583373:
                                                                        break label319;
                                                                     case -1521296309:
                                                                        break label311;
                                                                     case -950993646:
                                                                        break label316;
                                                                     case -599822480:
                                                                        break label318;
                                                                     case -570434487:
                                                                        break label315;
                                                                     case -508266080:
                                                                        break label310;
                                                                     case -106503167:
                                                                        break label312;
                                                                     case 338776616:
                                                                        break label313;
                                                                     case 366780769:
                                                                        break label320;
                                                                     case 562282880:
                                                                        break label314;
                                                                     case 569776042:
                                                                        break label322;
                                                                     case 911185730:
                                                                        break label317;
                                                                     case 1199691256:
                                                                        break label323;
                                                                     case 1489594858:
                                                                        break label321;
                                                                     default:
                                                                        break;
                                                                  }
                                                               }

                                                               var37 = 582718508;
                                                            }

                                                            try {
                                                               if (sampler != 0) {
                                                                  var37 = 42347077;
                                                                  GL33C.glDeleteSamplers(sampler);
                                                                  var37 = 1373578562;
                                                                  break label331;
                                                               }
                                                            } catch (Throwable var38) {
                                                               switch (OpaqueControlFlow.transformStateKey(var37)) {
                                                                  case -1687195543:
                                                                     break label332;
                                                                  case -1605583373:
                                                                     break label319;
                                                                  case -1521296309:
                                                                     break label311;
                                                                  case -950993646:
                                                                     break label316;
                                                                  case -599822480:
                                                                     break label318;
                                                                  case -570434487:
                                                                     break label315;
                                                                  case -508266080:
                                                                     break label310;
                                                                  case -106503167:
                                                                     break label312;
                                                                  case 338776616:
                                                                     break label313;
                                                                  case 366780769:
                                                                     break label320;
                                                                  case 562282880:
                                                                     break label314;
                                                                  case 569776042:
                                                                     break label322;
                                                                  case 911185730:
                                                                     break label317;
                                                                  case 1199691256:
                                                                     break label323;
                                                                  case 1489594858:
                                                                     break label321;
                                                                  default:
                                                                     break;
                                                               }
                                                            }

                                                            var37 = 1373578562;
                                                            break label331;
                                                         }

                                                         var37 = 677778822 ^ var37;
                                                         break label324;
                                                      }

                                                      var37 = 121468095 ^ var37;
                                                      break label324;
                                                   }

                                                   var37 = 1872863234 ^ var37;
                                                   break label324;
                                                }

                                                var37 = 608118539 ^ var37;
                                                break label324;
                                             }

                                             var37 = 428724686 ^ var37;
                                             break label324;
                                          }

                                          var37 = 523994043 ^ var37;
                                          break label324;
                                       }

                                       var37 = ionhxngxyxkqczre(var37, 548667394);
                                       break label324;
                                    }

                                    var37 = 1138877481 ^ var37;
                                    break label324;
                                 }

                                 var37 = 1572997475 ^ var37;
                                 break label324;
                              }

                              var37 = ionhxngxyxkqczre(var37, 9180773);
                              break label324;
                           }

                           var37 = ionhxngxyxkqczre(var37, 1862429749);
                           break label324;
                        }

                        var37 = 967864231 ^ var37;
                        break label324;
                     }

                     var37 = ionhxngxyxkqczre(var37, 1343411894);
                     break label324;
                  }

                  var37 = 1597323646 ^ var37;
                  break label324;
               }

               var37 = 335266100 ^ var37;
            }

            if (OpaqueControlFlow.transformStateKey(var37) != -664806312) {
               do {
                  while (OpaqueControlFlow.transformStateKey(var37) != -1687195543) {
                  }
               } while (
                  OpaqueControlFlow.transformStateKey(var37) != (932257332 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (650360977 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != -1349978920
                     || OpaqueControlFlow.transformStateKey(var37) != (847947633 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (629240134 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (1957747028 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (287526352 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != 985783257
                     || OpaqueControlFlow.transformStateKey(var37) != (495278966 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (295554933 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (23254833 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (920977508 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (198404680 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != (358204978 ^ var37)
                     || OpaqueControlFlow.transformStateKey(var37) != -664806312
                     || OpaqueControlFlow.transformStateKey(var37) != (1324816490 ^ var37)
               );

               throw new RuntimeException();
            }

            var37 = 575189470 ^ var37;
            break label353;
         }

         var37 = 1361167256;
         var37 = 368123547;
         var37 = 960711253;
      }

      byte var17 = (byte)(960711253 ^ var37);
      sampler = var17;
      vao = var17;
      progBlur = var17;
      progDown = var17;
      byte var18 = (byte)(960711253 ^ var37);
      bh = var18;
      bw = var18;
   }

   private static boolean init() {
      if (progDown != 0) {
         return true;
      } else {
         String var1 = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
         int var3 = compile(35633, var1);
         String var44 = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
         int var4 = compile(35632, var44);
         String var45 = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
         int var5 = compile(35632, var45);
         if (var3 != 0 && var4 != 0 && var5 != 0) {
            progDown = link(var3, var4);
            progBlur = link(var3, var5);
            GL33C.glDeleteShader(var3);
            GL33C.glDeleteShader(var4);
            GL33C.glDeleteShader(var5);
            if (progDown != 0 && progBlur != 0) {
               uDownTex = GL33C.glGetUniformLocation(progDown, "uTex");
               GL33C.glGetUniformLocation(progDown, "uTexel");
               uBlurTex = GL33C.glGetUniformLocation(progBlur, "uTex");
               uBlurDir = GL33C.glGetUniformLocation(progBlur, "uDir");
               vao = GL33C.glGenVertexArrays();
               sampler = GL33C.glGenSamplers();
               GL33C.glSamplerParameteri(sampler, 10241, 9729);
               GL33C.glSamplerParameteri(sampler, 10240, 9729);
               GL33C.glSamplerParameteri(sampler, 10242, 33071);
               GL33C.glSamplerParameteri(sampler, 10243, 33071);
               return true;
            } else {
               failed = true;
               return false;
            }
         } else {
            failed = true;
            return false;
         }
      }
   }

   private static boolean ensureTargets(int var0, int var1) {
      if (bw == var0 && bh == var1 && fbo[0] != 0) {
         return true;
      } else {
         for (int var11 = 0; var11 < 2; var11++) {
            if (fbo[var11] != 0) {
               GL33C.glDeleteFramebuffers(fbo[var11]);
            }

            if (tex[var11] != 0) {
               GL33C.glDeleteTextures(tex[var11]);
            }

            tex[var11] = GL33C.glGenTextures();
            GL33C.glActiveTexture(33984);
            int var10000 = GL33C.glGetInteger(32873);
            int var63 = tex[var11];
            GL33C.glBindTexture(3553, var63);
            ByteBuffer var89 = (ByteBuffer)null;
            GL33C.glTexImage2D(3553, 0, 32856, var0, var1, 0, 6408, 5121, var89);
            GL33C.glTexParameteri(3553, 10241, 9729);
            GL33C.glTexParameteri(3553, 10240, 9729);
            GL33C.glTexParameteri(3553, 10242, 33071);
            GL33C.glTexParameteri(3553, 10243, 33071);
            int var69 = var10000;
            GL33C.glBindTexture(3553, var69);
            fbo[var11] = GL33C.glGenFramebuffers();
            var10000 = GL33C.glGetInteger(36006);
            int var72 = fbo[var11];
            GL33C.glBindFramebuffer(36160, var72);
            int var86 = tex[var11];
            GL33C.glFramebufferTexture2D(36160, 36064, 3553, var86, 0);
            int var14 = GL33C.glCheckFramebufferStatus(36160);
            int var74 = var10000;
            GL33C.glBindFramebuffer(36160, var74);
            if (var14 != 36053) {
               failed = true;
               return false;
            }
         }

         bw = var0;
         bh = var1;
         return true;
      }
   }

   private static int compile(int var0, String var1) {
      int var4 = GL33C.glCreateShader(var0);
      GL33C.glShaderSource(var4, var1);
      GL33C.glCompileShader(var4);
      if (GL33C.glGetShaderi(var4, 35713) == 0) {
         GL33C.glDeleteShader(var4);
         return 0;
      } else {
         return var4;
      }
   }

   private static int link(int var0, int var1) {
      int var4 = GL33C.glCreateProgram();
      GL33C.glAttachShader(var4, var0);
      GL33C.glAttachShader(var4, var1);
      GL33C.glLinkProgram(var4);
      if (GL33C.glGetProgrami(var4, 35714) == 0) {
         GL33C.glDeleteProgram(var4);
         return 0;
      } else {
         return var4;
      }
   }

   private static int ionhxngxyxkqczre(int var0, int var1) {
      return var0 ^ var1;
   }
}
