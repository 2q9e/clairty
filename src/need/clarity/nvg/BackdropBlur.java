package need.clarity.nvg;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL33C;

public final class BackdropBlur {
   private static final String VERT = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
   private static final String FRAG_DOWN = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
   private static final String FRAG_BLUR = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
   private static final int DOWNSCALE = 4;
   private static boolean failed;
   private static int downsampleProgram;
   private static int blurProgram;
   private static int vertexArrayObject;
   private static int textureSampler;
   private static int downsampleTextureUniformLocation;
   private static int blurTextureUniformLocation;
   private static int blurDirectionUniformLocation;
   private static final int[] framebuffers = new int[2];
   private static final int[] textures = new int[2];
   private static int blurTargetWidth;
   private static int blurTargetHeight;
   private static int resultTexture;

   private BackdropBlur() {
   }

   public static int textureId() {
      return resultTexture;
   }

   public static int width() {
      return blurTargetWidth;
   }

   public static int height() {
      return blurTargetHeight;
   }

   public static void invalidate() {
      resultTexture = 0;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static int capture(int sourceTexture, int sourceWidth, int sourceHeight, int requestedPassCount) {
      int controlFlowState = 646624334;
      controlFlowState = 183550219;
      resultTexture = 0;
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
                                    GL33C.glBindVertexArray(vertexArrayObject);
                                    int boundSampler = textureSampler;
                                    GL33C.glBindSampler(0, boundSampler);
                                    int boundFramebuffer = framebuffers[0];
                                    GL33C.glBindFramebuffer(36160, boundFramebuffer);
                                    int blurWidth = blurTargetWidth;
                                    int blurHeight = blurTargetHeight;
                                    GL33C.glViewport(0, 0, blurWidth, blurHeight);
                                    GL33C.glUseProgram(downsampleProgram);
                                    GL33C.glUniform1i(downsampleTextureUniformLocation, 0);
                                    float texelWidth = 1.0F / sourceWidth;
                                    float texelHeight = 1.0F / sourceHeight;
                                    GL33C.glUniform2f(0, texelWidth, texelHeight);
                                    GL33C.glBindTexture(3553, sourceTexture);
                                    GL33C.glDrawArrays(4, 0, 3);
                                    int limitedPassCount = Math.min(4, requestedPassCount);
                                    passCount = Math.max(1, limitedPassCount);
                                    GL33C.glUseProgram(blurProgram);
                                    GL33C.glUniform1i(blurTextureUniformLocation, 0);
                                    passIndex = 0;
                                    controlFlowState = 1615491403;
                                 } catch (Throwable ignoredSetupFailure) {
                                    break label82;
                                 }

                                 label81:
                                 while (true) {
                                    label112: {
                                       try {
                                          if (passIndex < passCount) {
                                             controlFlowState = 230757956;
                                             float blurOffsetScale = 1.0F + passIndex * 0.9F;
                                             int verticalFramebuffer = framebuffers[1];
                                             GL33C.glBindFramebuffer(36160, verticalFramebuffer);
                                             int verticalTexture = textures[0];
                                             GL33C.glBindTexture(3553, verticalTexture);
                                             GL33C.glUniform2f(blurDirectionUniformLocation, blurOffsetScale / blurTargetWidth, 0.0F);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             int horizontalFramebuffer = framebuffers[0];
                                             GL33C.glBindFramebuffer(36160, horizontalFramebuffer);
                                             int horizontalTexture = textures[1];
                                             GL33C.glBindTexture(3553, horizontalTexture);
                                             GL33C.glUniform2f(blurDirectionUniformLocation, 0.0F, blurOffsetScale / blurTargetHeight);
                                             GL33C.glDrawArrays(4, 0, 3);
                                             passIndex++;
                                             break label112;
                                          }
                                       } catch (Throwable ignoredBlurPassFailure) {
                                          break label85;
                                       }

                                       controlFlowState = 1402625510;

                                       try {
                                          GL33C.glBindTexture(3553, previousTexture);
                                          GL33C.glBindSampler(0, 0);
                                          resultTexture = textures[0];
                                          int capturedResultTexture = resultTexture;
                                          controlFlowState = 1737441333;
                                          return capturedResultTexture;
                                       } catch (Throwable ignoredRestoreFailure) {
                                          if (controlFlowState == 1402625510) {
                                             // The shared failure epilogue yields failed=true and texture 0 for this state.
                                             failed = true;
                                             resultTexture = 0;
                                          }

                                          return 0;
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

                        }

                        controlFlowState = 960264309 ^ controlFlowState;
                        break label111;
                     }

                  }

                  failed = (byte)(889024048 ^ controlFlowState) != 0;
                  resultTexture = (byte)(889024049 ^ controlFlowState);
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
      resultTexture = 0;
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
                                                         {
                                                            int resourceIndex = 0;
                                                            try {
                                                               controlFlowState = 149961407;
                                                            } catch (Throwable ignoredInitialStateFailure) {
                                                               // The handler can observe either side of the protected local store.
                                                               switch (controlFlowState) {
                                                                  case 70285360:
                                                                     break label314;
                                                                  case 149961407:
                                                                     break label323;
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
                                                                     if (framebuffers[resourceIndex] != 0) {
                                                                        controlFlowState = 1187640040;
                                                                        GL33C.glDeleteFramebuffers(framebuffers[resourceIndex]);
                                                                        controlFlowState = 461893102;
                                                                        break label305;
                                                                     }
                                                                  } catch (Throwable ignoredFramebufferDeleteFailure) {
                                                                     break label317;
                                                                  }

                                                                  controlFlowState = 461893102;
                                                               }

                                                               label295: {
                                                                  try {
                                                                     if (textures[resourceIndex] != 0) {
                                                                        controlFlowState = 473337652;
                                                                        GL33C.glDeleteTextures(textures[resourceIndex]);
                                                                        controlFlowState = 1957321609;
                                                                        break label295;
                                                                     }
                                                                  } catch (Throwable ignoredTextureDeleteFailure) {
                                                                     break label310;
                                                                  }

                                                                  controlFlowState = 1957321609;
                                                               }

                                                               try {
                                                                  framebuffers[resourceIndex] = 0;
                                                                  textures[resourceIndex] = 0;
                                                                  resourceIndex++;
                                                               } catch (Throwable ignoredResourceResetFailure) {
                                                                  break label311;
                                                               }

                                                               controlFlowState = 315957435;
                                                               controlFlowState = 2111482262;
                                                               controlFlowState = 149961407;
                                                            }

                                                            controlFlowState = 1259941181;

                                                            label282: {
                                                               try {
                                                                  if (downsampleProgram != 0) {
                                                                     controlFlowState = 1491738530;
                                                                     GL33C.glDeleteProgram(downsampleProgram);
                                                                     controlFlowState = 1002437513;
                                                                     break label282;
                                                                  }
                                                               } catch (Throwable ignoredDownProgramDeleteFailure) {
                                                                  break label316;
                                                               }

                                                               controlFlowState = 1002437513;
                                                            }

                                                            label274: {
                                                               try {
                                                                  if (blurProgram != 0) {
                                                                     controlFlowState = 1060428928;
                                                                     GL33C.glDeleteProgram(blurProgram);
                                                                     controlFlowState = 1144963829;
                                                                     break label274;
                                                                  }
                                                               } catch (Throwable ignoredBlurProgramDeleteFailure) {
                                                                  break label312;
                                                               }

                                                               controlFlowState = 1144963829;
                                                            }

                                                            label266: {
                                                               try {
                                                                  if (vertexArrayObject != 0) {
                                                                     controlFlowState = 1946785726;
                                                                     GL33C.glDeleteVertexArrays(vertexArrayObject);
                                                                     controlFlowState = 582718508;
                                                                     break label266;
                                                                  }
                                                               } catch (Throwable ignoredVertexArrayDeleteFailure) {
                                                                  break label319;
                                                               }

                                                               controlFlowState = 582718508;
                                                            }

                                                            try {
                                                               if (textureSampler != 0) {
                                                                  controlFlowState = 42347077;
                                                                  GL33C.glDeleteSamplers(textureSampler);
                                                                  controlFlowState = 1373578562;
                                                                  break label331;
                                                               }
                                                            } catch (Throwable ignoredSamplerDeleteFailure) {
                                                               break label313;
                                                            }

                                                            controlFlowState = 1373578562;
                                                            break label331;
                                                         }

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

                                    }

                                    controlFlowState = 1138877481 ^ controlFlowState;
                                    break label324;
                                 }

                                 controlFlowState = 1572997475 ^ controlFlowState;
                                 break label324;
                              }

                           }

                           controlFlowState = xorControlState(controlFlowState, 1862429749);
                           break label324;
                        }

                     }

                  }

               }

               controlFlowState = 335266100 ^ controlFlowState;
            }

            if (controlFlowState != 453770123) {
               // The state is unchanged in this loop, so a rejected state never escapes.
               while (true) {
               }
            }

            controlFlowState = 575189470 ^ controlFlowState;
            break label353;
         }

         controlFlowState = 1361167256;
         controlFlowState = 368123547;
         controlFlowState = 960711253;
      }

      byte zeroHandle = (byte)(960711253 ^ controlFlowState);
      textureSampler = zeroHandle;
      vertexArrayObject = zeroHandle;
      blurProgram = zeroHandle;
      downsampleProgram = zeroHandle;
      byte zeroDimension = (byte)(960711253 ^ controlFlowState);
      blurTargetHeight = zeroDimension;
      blurTargetWidth = zeroDimension;
   }

   private static boolean init() {
      if (downsampleProgram != 0) {
         return true;
      } else {
         String vertexShaderSource = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
         int vertexShader = compile(35633, vertexShaderSource);
         String downsampleShaderSource = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
         int downsampleShader = compile(35632, downsampleShaderSource);
         String blurShaderSource = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
         int blurShader = compile(35632, blurShaderSource);
         if (vertexShader != 0 && downsampleShader != 0 && blurShader != 0) {
            downsampleProgram = link(vertexShader, downsampleShader);
            blurProgram = link(vertexShader, blurShader);
            GL33C.glDeleteShader(vertexShader);
            GL33C.glDeleteShader(downsampleShader);
            GL33C.glDeleteShader(blurShader);
            if (downsampleProgram != 0 && blurProgram != 0) {
               downsampleTextureUniformLocation = GL33C.glGetUniformLocation(downsampleProgram, "uTex");
               GL33C.glGetUniformLocation(downsampleProgram, "uTexel");
               blurTextureUniformLocation = GL33C.glGetUniformLocation(blurProgram, "uTex");
               blurDirectionUniformLocation = GL33C.glGetUniformLocation(blurProgram, "uDir");
               vertexArrayObject = GL33C.glGenVertexArrays();
               textureSampler = GL33C.glGenSamplers();
               GL33C.glSamplerParameteri(textureSampler, 10241, 9729);
               GL33C.glSamplerParameteri(textureSampler, 10240, 9729);
               GL33C.glSamplerParameteri(textureSampler, 10242, 33071);
               GL33C.glSamplerParameteri(textureSampler, 10243, 33071);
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
      if (blurTargetWidth == targetWidth && blurTargetHeight == targetHeight && framebuffers[0] != 0) {
         return true;
      } else {
         for (int targetIndex = 0; targetIndex < 2; targetIndex++) {
            if (framebuffers[targetIndex] != 0) {
               GL33C.glDeleteFramebuffers(framebuffers[targetIndex]);
            }

            if (textures[targetIndex] != 0) {
               GL33C.glDeleteTextures(textures[targetIndex]);
            }

            textures[targetIndex] = GL33C.glGenTextures();
            GL33C.glActiveTexture(33984);
            int previousBinding = GL33C.glGetInteger(32873);
            int textureId = textures[targetIndex];
            GL33C.glBindTexture(3553, textureId);
            ByteBuffer emptyPixels = (ByteBuffer)null;
            GL33C.glTexImage2D(3553, 0, 32856, targetWidth, targetHeight, 0, 6408, 5121, emptyPixels);
            GL33C.glTexParameteri(3553, 10241, 9729);
            GL33C.glTexParameteri(3553, 10240, 9729);
            GL33C.glTexParameteri(3553, 10242, 33071);
            GL33C.glTexParameteri(3553, 10243, 33071);
            int previousTexture = previousBinding;
            GL33C.glBindTexture(3553, previousTexture);
            framebuffers[targetIndex] = GL33C.glGenFramebuffers();
            previousBinding = GL33C.glGetInteger(36006);
            int framebufferId = framebuffers[targetIndex];
            GL33C.glBindFramebuffer(36160, framebufferId);
            int framebufferTexture = textures[targetIndex];
            GL33C.glFramebufferTexture2D(36160, 36064, 3553, framebufferTexture, 0);
            int framebufferStatus = GL33C.glCheckFramebufferStatus(36160);
            int previousFramebuffer = previousBinding;
            GL33C.glBindFramebuffer(36160, previousFramebuffer);
            if (framebufferStatus != 36053) {
               failed = true;
               return false;
            }
         }

         blurTargetWidth = targetWidth;
         blurTargetHeight = targetHeight;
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

   private static int xorControlState(int state, int mask) {
      return state ^ mask;
   }
}
