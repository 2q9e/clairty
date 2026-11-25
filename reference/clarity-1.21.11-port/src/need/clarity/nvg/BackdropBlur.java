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
   public static int capture(int sourceTexture, int sourceWidth, int sourceHeight, int requestedPassCount) {
      int controlFlowState = 646624334;
      controlFlowState = 183550219;
      resultTex = 0;
      if (!failed) {
         controlFlowState = 926078806;
         if (sourceTexture != 0) {
            controlFlowState = 88710885;
            if (sourceWidth > 0) {
               controlFlowState = 1532141045;
               if (sourceHeight > 0) {
                  controlFlowState = 466312270;

                  label111: {
                     try {
                        if (!init()) {
                           controlFlowState = 91947549;
                           controlFlowState = 774603597;
                           return 0;
                        }
                     } catch (Throwable ignoredInitializationFailure) {
                        controlFlowState = 889024049;
                        break label111;
                     }

                     controlFlowState = 47431677;

                     try {
                        int downscaledWidth = sourceWidth / 4;
                        int targetWidth = Math.max(1, downscaledWidth);
                        int downscaledHeight = sourceHeight / 4;
                        if (!ensureTargets(targetWidth, Math.max(1, downscaledHeight))) {
                           controlFlowState = 894933043;
                           controlFlowState = 969196369;
                           return 0;
                        }
                     } catch (Throwable ignoredTargetAllocationFailure) {
                        controlFlowState = 889024049;
                        break label111;
                     }

                     controlFlowState = 548518807;

                     label86: {
                        label85: {
                           label119: {
                              label82: {
                                 int passCount;
                                 int passIndex;
                                 int previousTexture;
                                 try {
                                    GL33C.glActiveTexture(33984);
                                    previousTexture = GL33C.glGetInteger(32873);
                                    GL33C.glDisable(3042);
                                    GL33C.glDisable(2929);
                                    GL33C.glDisable(2884);
                                    GL33C.glDisable(3089);
                                    GL33C.glDisable(2960);
                                    GL33C.glColorMask(true, true, true, true);
                                    GL33C.glBindVertexArray(vao);
                                    int boundSampler = sampler;
                                    GL33C.glBindSampler(0, boundSampler);
                                    int boundFramebuffer = fbo[0];
                                    GL33C.glBindFramebuffer(36160, boundFramebuffer);
                                    int blurWidth = bw;
                                    int blurHeight = bh;
                                    GL33C.glViewport(0, 0, blurWidth, blurHeight);
                                    GL33C.glUseProgram(progDown);
                                    GL33C.glUniform1i(uDownTex, 0);
                                    float texelWidth = 1.0F / sourceWidth;
                                    float texelHeight = 1.0F / sourceHeight;
                                    GL33C.glUniform2f(0, texelWidth, texelHeight);
                                    GL33C.glBindTexture(3553, sourceTexture);
                                    GL33C.glDrawArrays(4, 0, 3);
                                    int limitedPassCount = Math.min(4, requestedPassCount);
                                    passCount = Math.max(1, limitedPassCount);
                                    GL33C.glUseProgram(progBlur);
                                    GL33C.glUniform1i(uBlurTex, 0);
                                    passIndex = 0;
                                    controlFlowState = 1615491403;
                                 } catch (Throwable ignoredSetupFailure) {
                                    switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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
                                          if (passIndex < passCount) {
                                             controlFlowState = 230757956;
                                             float blurOffsetScale = 1.0F + passIndex * 0.9F;
                                             int verticalFramebuffer = fbo[1];
                                             GL33C.glBindFramebuffer(36160, verticalFramebuffer);
                                             int verticalTexture = tex[0];
                                             GL33C.glBindTexture(3553, verticalTexture);
                                             GL33C.glUniform2f(uBlurDir, blurOffsetScale / bw, 0.0F);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             int horizontalFramebuffer = fbo[0];
                                             GL33C.glBindFramebuffer(36160, horizontalFramebuffer);
                                             int horizontalTexture = tex[1];
                                             GL33C.glBindTexture(3553, horizontalTexture);
                                             GL33C.glUniform2f(uBlurDir, 0.0F, blurOffsetScale / bh);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             passIndex++;
                                             break label112;
                                          }
                                       } catch (Throwable ignoredBlurPassFailure) {
                                          switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                       controlFlowState = 1402625510;

                                       try {
                                          GL33C.glBindTexture(3553, previousTexture);
                                          GL33C.glBindSampler(0, 0);
                                          resultTex = tex[0];
                                          int resultTexture = resultTex;
                                          controlFlowState = 1737441333;
                                          return resultTexture;
                                       } catch (Throwable ignoredRestoreFailure) {
                                          switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                    controlFlowState = 1712657644;
                                    controlFlowState = 497826758;
                                    controlFlowState = 1615491403;
                                 }
                              }

                              controlFlowState = 340579750 ^ controlFlowState;
                              break label111;
                           }

                           controlFlowState = 1734816727 ^ controlFlowState;
                           break label111;
                        }

                        controlFlowState = 960264309 ^ controlFlowState;
                        break label111;
                     }

                     controlFlowState = ionhxngxyxkqczre(controlFlowState, 1421287290);
                  }

                  failed = (byte)(889024048 ^ controlFlowState) != 0;
                  resultTex = (byte)(889024049 ^ controlFlowState);
                  return (byte)(889024049 ^ controlFlowState);
               }

               controlFlowState = 655016319;
            } else {
               controlFlowState = 655016319;
            }
         } else {
            controlFlowState = 655016319;
         }
      } else {
         controlFlowState = 655016319;
      }

      return 0;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static void dispose() {
      int controlFlowState = 968693107;
      controlFlowState = 660093819;
      resultTex = 0;
      controlFlowState = 70285360;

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
                                                            int resourceIndex = 0;
                                                            try {
                                                               controlFlowState = 149961407;
                                                            } catch (Throwable ignoredInitialStateFailure) {
                                                               switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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
                                                                     if (resourceIndex >= 2) {
                                                                        break;
                                                                     }

                                                                     controlFlowState = 862842381;
                                                                     if (fbo[resourceIndex] != 0) {
                                                                        controlFlowState = 1187640040;
                                                                        GL33C.glDeleteFramebuffers(fbo[resourceIndex]);
                                                                        controlFlowState = 461893102;
                                                                        break label305;
                                                                     }
                                                                  } catch (Throwable ignoredFramebufferDeleteFailure) {
                                                                     switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                                  controlFlowState = 461893102;
                                                               }

                                                               label295: {
                                                                  try {
                                                                     if (tex[resourceIndex] != 0) {
                                                                        controlFlowState = 473337652;
                                                                        GL33C.glDeleteTextures(tex[resourceIndex]);
                                                                        controlFlowState = 1957321609;
                                                                        break label295;
                                                                     }
                                                                  } catch (Throwable ignoredTextureDeleteFailure) {
                                                                     switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                                  controlFlowState = 1957321609;
                                                               }

                                                               try {
                                                                  fbo[resourceIndex] = 0;
                                                                  tex[resourceIndex] = 0;
                                                                  resourceIndex++;
                                                               } catch (Throwable ignoredResourceResetFailure) {
                                                                  switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                               controlFlowState = 315957435;
                                                               controlFlowState = 2111482262;
                                                               controlFlowState = 149961407;
                                                            }

                                                            controlFlowState = 1259941181;

                                                            label282: {
                                                               try {
                                                                  if (progDown != 0) {
                                                                     controlFlowState = 1491738530;
                                                                     GL33C.glDeleteProgram(progDown);
                                                                     controlFlowState = 1002437513;
                                                                     break label282;
                                                                  }
                                                               } catch (Throwable ignoredDownProgramDeleteFailure) {
                                                                  switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                               controlFlowState = 1002437513;
                                                            }

                                                            label274: {
                                                               try {
                                                                  if (progBlur != 0) {
                                                                     controlFlowState = 1060428928;
                                                                     GL33C.glDeleteProgram(progBlur);
                                                                     controlFlowState = 1144963829;
                                                                     break label274;
                                                                  }
                                                               } catch (Throwable ignoredBlurProgramDeleteFailure) {
                                                                  switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                               controlFlowState = 1144963829;
                                                            }

                                                            label266: {
                                                               try {
                                                                  if (vao != 0) {
                                                                     controlFlowState = 1946785726;
                                                                     GL33C.glDeleteVertexArrays(vao);
                                                                     controlFlowState = 582718508;
                                                                     break label266;
                                                                  }
                                                               } catch (Throwable ignoredVertexArrayDeleteFailure) {
                                                                  switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                               controlFlowState = 582718508;
                                                            }

                                                            try {
                                                               if (sampler != 0) {
                                                                  controlFlowState = 42347077;
                                                                  GL33C.glDeleteSamplers(sampler);
                                                                  controlFlowState = 1373578562;
                                                                  break label331;
                                                               }
                                                            } catch (Throwable ignoredSamplerDeleteFailure) {
                                                               switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                                            controlFlowState = 1373578562;
                                                            break label331;
                                                         }

                                                         controlFlowState = 677778822 ^ controlFlowState;
                                                         break label324;
                                                      }

                                                      controlFlowState = 121468095 ^ controlFlowState;
                                                      break label324;
                                                   }

                                                   controlFlowState = 1872863234 ^ controlFlowState;
                                                   break label324;
                                                }

                                                controlFlowState = 608118539 ^ controlFlowState;
                                                break label324;
                                             }

                                             controlFlowState = 428724686 ^ controlFlowState;
                                             break label324;
                                          }

                                          controlFlowState = 523994043 ^ controlFlowState;
                                          break label324;
                                       }

                                       controlFlowState = ionhxngxyxkqczre(controlFlowState, 548667394);
                                       break label324;
                                    }

                                    controlFlowState = 1138877481 ^ controlFlowState;
                                    break label324;
                                 }

                                 controlFlowState = 1572997475 ^ controlFlowState;
                                 break label324;
                              }

                              controlFlowState = ionhxngxyxkqczre(controlFlowState, 9180773);
                              break label324;
                           }

                           controlFlowState = ionhxngxyxkqczre(controlFlowState, 1862429749);
                           break label324;
                        }

                        controlFlowState = 967864231 ^ controlFlowState;
                        break label324;
                     }

                     controlFlowState = ionhxngxyxkqczre(controlFlowState, 1343411894);
                     break label324;
                  }

                  controlFlowState = 1597323646 ^ controlFlowState;
                  break label324;
               }

               controlFlowState = 335266100 ^ controlFlowState;
            }

            if (OpaqueControlFlow.transformStateKey(controlFlowState) != -664806312) {
               do {
                  while (OpaqueControlFlow.transformStateKey(controlFlowState) != -1687195543) {
                  }
               } while (
                  OpaqueControlFlow.transformStateKey(controlFlowState) != (932257332 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (650360977 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != -1349978920
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (847947633 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (629240134 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (1957747028 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (287526352 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != 985783257
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (495278966 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (295554933 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (23254833 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (920977508 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (198404680 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (358204978 ^ controlFlowState)
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != -664806312
                     || OpaqueControlFlow.transformStateKey(controlFlowState) != (1324816490 ^ controlFlowState)
               );

               throw new RuntimeException();
            }

            controlFlowState = 575189470 ^ controlFlowState;
            break label353;
         }

         controlFlowState = 1361167256;
         controlFlowState = 368123547;
         controlFlowState = 960711253;
      }

      byte zeroHandle = (byte)(960711253 ^ controlFlowState);
      sampler = zeroHandle;
      vao = zeroHandle;
      progBlur = zeroHandle;
      progDown = zeroHandle;
      byte zeroDimension = (byte)(960711253 ^ controlFlowState);
      bh = zeroDimension;
      bw = zeroDimension;
   }

   private static boolean init() {
      if (progDown != 0) {
         return true;
      } else {
         String vertexShaderSource = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
         int vertexShader = compile(35633, vertexShaderSource);
         String downsampleShaderSource = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
         int downsampleShader = compile(35632, downsampleShaderSource);
         String blurShaderSource = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
         int blurShader = compile(35632, blurShaderSource);
         if (vertexShader != 0 && downsampleShader != 0 && blurShader != 0) {
            progDown = link(vertexShader, downsampleShader);
            progBlur = link(vertexShader, blurShader);
            GL33C.glDeleteShader(vertexShader);
            GL33C.glDeleteShader(downsampleShader);
            GL33C.glDeleteShader(blurShader);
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

   private static boolean ensureTargets(int targetWidth, int targetHeight) {
      if (bw == targetWidth && bh == targetHeight && fbo[0] != 0) {
         return true;
      } else {
         for (int targetIndex = 0; targetIndex < 2; targetIndex++) {
            if (fbo[targetIndex] != 0) {
               GL33C.glDeleteFramebuffers(fbo[targetIndex]);
            }

            if (tex[targetIndex] != 0) {
               GL33C.glDeleteTextures(tex[targetIndex]);
            }

            tex[targetIndex] = GL33C.glGenTextures();
            GL33C.glActiveTexture(33984);
            int previousBinding = GL33C.glGetInteger(32873);
            int textureId = tex[targetIndex];
            GL33C.glBindTexture(3553, textureId);
            ByteBuffer emptyPixels = (ByteBuffer)null;
            GL33C.glTexImage2D(3553, 0, 32856, targetWidth, targetHeight, 0, 6408, 5121, emptyPixels);
            GL33C.glTexParameteri(3553, 10241, 9729);
            GL33C.glTexParameteri(3553, 10240, 9729);
            GL33C.glTexParameteri(3553, 10242, 33071);
            GL33C.glTexParameteri(3553, 10243, 33071);
            int previousTexture = previousBinding;
            GL33C.glBindTexture(3553, previousTexture);
            fbo[targetIndex] = GL33C.glGenFramebuffers();
            previousBinding = GL33C.glGetInteger(36006);
            int framebufferId = fbo[targetIndex];
            GL33C.glBindFramebuffer(36160, framebufferId);
            int framebufferTexture = tex[targetIndex];
            GL33C.glFramebufferTexture2D(36160, 36064, 3553, framebufferTexture, 0);
            int framebufferStatus = GL33C.glCheckFramebufferStatus(36160);
            int previousFramebuffer = previousBinding;
            GL33C.glBindFramebuffer(36160, previousFramebuffer);
            if (framebufferStatus != 36053) {
               failed = true;
               return false;
            }
         }

         bw = targetWidth;
         bh = targetHeight;
         return true;
      }
   }

   private static int compile(int shaderType, String shaderSource) {
      int shaderId = GL33C.glCreateShader(shaderType);
      GL33C.glShaderSource(shaderId, shaderSource);
      GL33C.glCompileShader(shaderId);
      if (GL33C.glGetShaderi(shaderId, 35713) == 0) {
         GL33C.glDeleteShader(shaderId);
         return 0;
      } else {
         return shaderId;
      }
   }

   private static int link(int vertexShader, int fragmentShader) {
      int programId = GL33C.glCreateProgram();
      GL33C.glAttachShader(programId, vertexShader);
      GL33C.glAttachShader(programId, fragmentShader);
      GL33C.glLinkProgram(programId);
      if (GL33C.glGetProgrami(programId, 35714) == 0) {
         GL33C.glDeleteProgram(programId);
         return 0;
      } else {
         return programId;
      }
   }

   private static int ionhxngxyxkqczre(int state, int xorMask) {
      return state ^ xorMask;
   }
}
