package agilify;

import java.awt.EventQueue;

public class Main {
    public static void main(String[] args) {
        
    	DBInitializer.initializeDB();
        
        // render UI to login
    	EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    LoginUI loginFrame = new LoginUI();
                    loginFrame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}

