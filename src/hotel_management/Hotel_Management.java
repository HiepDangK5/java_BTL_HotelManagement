/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hotel_management;

/**
 *
 * @author phucd
 */
import hotel_management.Views.LoginView;
import hotel_management.Views.GuestRegisterView;
import javax.swing.*;

public class Hotel_Management {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Đăng nhập Hệ thống", "Đăng ký Khách hàng", "Thoát"};
            int choice = JOptionPane.showOptionDialog(null,
                "Chào mừng đến với Hệ thống Quản lý Khách sạn",
                "Hệ thống Khách sạn",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);
            
            switch (choice) {
                case 0:
                    new LoginView().setVisible(true);
                    break;
                case 1:
                    new GuestRegisterView().setVisible(true);
                    break;
                default:
                    System.exit(0);
            }
        });
    }
}