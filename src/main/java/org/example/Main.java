package org.example;
import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import java.nio.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

public class Main {

    //Window handler
    private long window;

    //Adjustable background color components
    private float bgRed = 1.0f;
    private float bgGreen = 1.0f;
    private float bgBlue = 1.0f;

    private final float colorStep = 0.05f;  //stepsize(speed) of changing colors

    public void run() {
        System.out.println("Hello LWJGL!");
        System.out.println("Adjust background color with keys:");
        System.out.println("R/F: Increase/Decrease Red");
        System.out.println("G/V: Increase/Decrease Green");
        System.out.println("B/N: Increase/Decrease Blue");
        System.out.println("ESC: Exit");

        init();
        loop();

        //Free the window callbacks and destroy the window
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);

        //Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    private void init() {
        //etup an error callback. The default implementation
        // will print the error message in System.err.
        GLFWErrorCallback.createPrint(System.err).set();

        // Initialize GLFW. Most GLFW functions will not work before doing this.
        if ( !glfwInit() )
            throw new IllegalStateException("Unable to initialize GLFW");

        // Configure GLFW
        glfwDefaultWindowHints(); // optional, the current window hints are already the default
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // the window will stay hidden after creation
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE); // the window will be resizable

        // Create the window
        window = glfwCreateWindow(1000, 800, "Hello World!", NULL, NULL);
        if ( window == NULL )
            throw new RuntimeException("Failed to create the GLFW window");

        // Setup a key callback. It will be called every time a key is pressed, repeated or released.
        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            if ( key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE )
                glfwSetWindowShouldClose(window, true); // We will detect this in the rendering loop
        });

        // Get the thread stack and push a new frame
        try ( MemoryStack stack = stackPush() ) {
            IntBuffer pWidth = stack.mallocInt(1); // int*
            IntBuffer pHeight = stack.mallocInt(1); // int*

            // Get the window size passed to glfwCreateWindow
            glfwGetWindowSize(window, pWidth, pHeight);

            // Get the resolution of the primary monitor
            GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());

            // Center the window
            glfwSetWindowPos(
                    window,
                    (vidmode.width() - pWidth.get(0)) / 2,
                    (vidmode.height() - pHeight.get(0)) / 2
            );
        } // the stack frame is popped automatically


        // Make the OpenGL context current
        glfwMakeContextCurrent(window);
        // Enable v-sync
        glfwSwapInterval(1);

        // Make the window visible
        glfwShowWindow(window);
    }

    private void loop() {
        GL.createCapabilities();

        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, 1000, 0, 800, -1, 1);
        glMatrixMode(GL_MODELVIEW);

        float stickmanX = 400f;
        float stickmanY = 200f;
        float speed = 300f; // adjust speed here(pixels per second)

        double lastTime = glfwGetTime();

        while (!glfwWindowShouldClose(window)) {
            double currentTime = glfwGetTime();
            float deltaTime = (float)(currentTime - lastTime);
            lastTime = currentTime;

            // Input handling for stickman movement
            boolean moving = false;
            if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS || glfwGetKey(window, GLFW_KEY_UP) == GLFW_PRESS) {
                stickmanY += speed * deltaTime;
                moving = true;
            }
            if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS || glfwGetKey(window, GLFW_KEY_DOWN) == GLFW_PRESS) {
                stickmanY -= speed * deltaTime;
                moving = true;
            }
            if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS || glfwGetKey(window, GLFW_KEY_LEFT) == GLFW_PRESS) {
                stickmanX -= speed * deltaTime;
                moving = true;
            }
            if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS || glfwGetKey(window, GLFW_KEY_RIGHT) == GLFW_PRESS) {
                stickmanX += speed * deltaTime;
                moving = true;
            }

            // Input for background color adjustment
            if (glfwGetKey(window, GLFW_KEY_R) == GLFW_PRESS) {
                bgRed = Math.min(bgRed + colorStep, 1.0f);
            }
            if (glfwGetKey(window, GLFW_KEY_F) == GLFW_PRESS) {
                bgRed = Math.max(bgRed - colorStep, 0.0f);
            }
            if (glfwGetKey(window, GLFW_KEY_G) == GLFW_PRESS) {
                bgGreen = Math.min(bgGreen + colorStep, 1.0f);
            }
            if (glfwGetKey(window, GLFW_KEY_V) == GLFW_PRESS) {
                bgGreen = Math.max(bgGreen - colorStep, 0.0f);
            }
            if (glfwGetKey(window, GLFW_KEY_B) == GLFW_PRESS) {
                bgBlue = Math.min(bgBlue + colorStep, 1.0f);
            }
            if (glfwGetKey(window, GLFW_KEY_N) == GLFW_PRESS) {
                bgBlue = Math.max(bgBlue - colorStep, 0.0f);
            }

            // Clear the screen with adjustable background color
            glClearColor(bgRed, bgGreen, bgBlue, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glLoadIdentity();

            // Draw stickman (black color)
            glColor3f(0, 0, 0);

            //Body
            glLineWidth(3.0f);
            glBegin(GL_LINES);
            glVertex2f(stickmanX, stickmanY + 100);
            glVertex2f(stickmanX, stickmanY);
            glEnd();

            //Head (circle)
            glBegin(GL_POLYGON);
            for (int i = 0; i < 360; i++) {
                double angle = Math.toRadians(i);
                double x = stickmanX + Math.cos(angle) * 20;
                double y = stickmanY + 120 + Math.sin(angle) * 20;
                glVertex2d(x, y);
            }
            glEnd();

            //Legs and Arms with movement animation if moving
            if (moving) {
                float time = (float) currentTime;
                float swing = (float) Math.sin(time * 5) * 30;
                float swing2 = (float) Math.sin(time * 5) * 20;

                //Left arm
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY + 80);
                glVertex2f(stickmanX - swing2, stickmanY + 50);
                glEnd();

                //Right arm
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY + 80);
                glVertex2f(stickmanX + swing2, stickmanY + 50);
                glEnd();

                //Left leg
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY);
                glVertex2f(stickmanX - swing, stickmanY - 50);
                glEnd();

                //Right leg
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY);
                glVertex2f(stickmanX + swing, stickmanY - 50);
                glEnd();

            } else {
                //Static arms when idle
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY + 80);
                glVertex2f(stickmanX - 20, stickmanY + 50);
                glEnd();

                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY + 80);
                glVertex2f(stickmanX + 20, stickmanY + 50);
                glEnd();

                // Static legs when idle
                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY);
                glVertex2f(stickmanX - 20, stickmanY - 50);
                glEnd();

                glBegin(GL_LINES);
                glVertex2f(stickmanX, stickmanY);
                glVertex2f(stickmanX + 20, stickmanY - 50);
                glEnd();
            }

            glfwSwapBuffers(window);
            glfwPollEvents();
        }
    }

    public static void main(String[] args) {
        new Main().run();
    }
}
