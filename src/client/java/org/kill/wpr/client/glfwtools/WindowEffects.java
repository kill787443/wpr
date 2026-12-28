package org.kill.wpr.client.glfwtools;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;

import java.nio.IntBuffer;

public class WindowEffects {
    static int ticksLeft;
    static float effectIntensity;
    static boolean inEffect;
    static IntBuffer xBuf = BufferUtils.createIntBuffer(1);
    static IntBuffer yBuf = BufferUtils.createIntBuffer(1);
    static int origX;
    static int origXsize;
    static int origY;
    static int origYsize;
    static long windowHandle;
    static Window window;
    static boolean controlledShake;
    static boolean wasFullscreen;
    static boolean wasMaximized;
    static MinecraftClient client;
    static int everyNtick;
    static int totalTicks = 0;
    static boolean hasOrig;

    public static void init() {
        client = MinecraftClient.getInstance();
        window = client.getWindow();
        windowHandle = window.getHandle();
        ticksLeft = 0;
        effectIntensity = 0F;
        everyNtick = 1;
        hasOrig = false;
    }

    static void captureOrig() {
        if (hasOrig) return;
        GLFW.glfwGetWindowPos(windowHandle, xBuf, yBuf);
        origX = xBuf.get(0);
        origY = yBuf.get(0);
        GLFW.glfwGetWindowSize(windowHandle, xBuf, yBuf);
        origXsize = xBuf.get(0);
        origYsize = yBuf.get(0);
        wasFullscreen = window.isFullscreen();
        wasMaximized = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE;
        hasOrig = true;
    }

    public static void shake(int ticks, float intensity, boolean controlled, int everyNticks) {
        if (inEffect) return;
        captureOrig();
        inEffect = true; System.out.println("SHAKe orig="+origX+","+origY+" size="+origXsize+"x"+origYsize+" max="+wasMaximized+" fs="+wasFullscreen);
        ticksLeft = ticks;
        effectIntensity = intensity;
        controlledShake = controlled;
        everyNtick = everyNticks;
    }

    public static void moveBy(int dx, int dy) {
        captureOrig();
        GLFW.glfwGetWindowPos(windowHandle, xBuf, yBuf);
        GLFW.glfwSetWindowPos(windowHandle, xBuf.get(0) + dx, yBuf.get(0) + dy);
    }

    public static void move(int x, int y) {
        captureOrig();
        GLFW.glfwSetWindowPos(windowHandle, x, y);
    }

    public static void resize(int w, int h) {
        captureOrig();
        window.setWindowedSize(w, h);
    }

    public static void setFullscreen(boolean boo) {
        if (boo == window.isFullscreen()) return;
        captureOrig();
        window.toggleFullscreen();
    }

    public static void setMaximized(boolean boo) {
        boolean isMax = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE;
        if (boo == isMax) return;
        captureOrig();
        if (boo) GLFW.glfwMaximizeWindow(windowHandle); else GLFW.glfwRestoreWindow(windowHandle);
    }

    public static void restore() {
        if (!hasOrig) return;
        if (wasFullscreen != window.isFullscreen()) window.toggleFullscreen();
        boolean isMax = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE;
        if (wasMaximized && !isMax) GLFW.glfwMaximizeWindow(windowHandle);
        if (!wasMaximized && isMax) GLFW.glfwRestoreWindow(windowHandle);
        if (!wasFullscreen && !wasMaximized) {
            GLFW.glfwSetWindowPos(windowHandle, origX, origY);
            window.setWindowedSize(origXsize, origYsize);
        }
        inEffect = false;
        ticksLeft = 0;
        effectIntensity = 0F;
        hasOrig = false;
    }

    public static void tick() {
        if (window == null) { init(); return; }
        totalTicks++;
        if (!inEffect) return;
        ticksLeft--;
        if (totalTicks % everyNtick != 0 || ticksLeft==0) return;
        GLFW.glfwGetWindowPos(windowHandle, xBuf, yBuf);
        int x, y;
        if (controlledShake) { x = origX; y = origY; } else { x = xBuf.get(0); y = yBuf.get(0); }
        int offsetx = (int) ((Math.random() * 2 - 1) * effectIntensity);
        int offsety = (int) ((Math.random() * 2 - 1) * effectIntensity);
        GLFW.glfwSetWindowPos(windowHandle, x + offsetx, y - offsety);
    }
}
