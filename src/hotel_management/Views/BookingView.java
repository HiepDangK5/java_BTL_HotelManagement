/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hotel_management.Views;

/**
 *
 * @author phucd
 */
import hotel_management.Controllers.BookingController;
import hotel_management.Controllers.RoomController;
import hotel_management.Controllers.RoomBookedController;
import hotel_management.Controllers.RoomTypeController;
import hotel_management.Models.Booking;
import hotel_management.Models.Room;
import hotel_management.Models.RoomBooked;
import hotel_management.Models.RoomType;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BookingView extends JFrame {
    private BookingController bookingController;
    private RoomController roomController;
    private RoomBookedController roomBookedController;
    private RoomTypeController roomTypeController;
    private int currentEmployeeId;
    private JTable table;
    private DefaultTableModel tableModel;
    
    public BookingView(int employeeId) {
        this.currentEmployeeId = employeeId;
        bookingController = new BookingController();
        roomController = new RoomController();
        roomBookedController = new RoomBookedController();
        roomTypeController = new RoomTypeController();
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setTitle("Quản lý Đặt phòng");
        setSize(1400, 700);
        setLocationRelativeTo(null);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JButton btnConfirm = new JButton("Xác nhận & Gán phòng");
        btnConfirm.setBackground(new Color(46, 204, 113));
        btnConfirm.setForeground(Color.WHITE);
        
        JButton btnCheckIn = new JButton("Check-in");
        btnCheckIn.setBackground(new Color(52, 152, 219));
        btnCheckIn.setForeground(Color.WHITE);
        
        JButton btnManageServices = new JButton("Quản lý Dịch vụ");
        btnManageServices.setBackground(new Color(155, 89, 182));
        btnManageServices.setForeground(Color.WHITE);
        
        JButton btnCancel = new JButton("Hủy booking");
        btnCancel.setBackground(new Color(231, 76, 60));
        btnCancel.setForeground(Color.WHITE);
        
        JButton btnRefresh = new JButton("Làm mới");
        btnRefresh.setBackground(new Color(149, 165, 166));
        btnRefresh.setForeground(Color.WHITE);
        
        btnConfirm.addActionListener(e -> confirmBooking());
        btnCheckIn.addActionListener(e -> checkIn());
        btnManageServices.addActionListener(e -> manageServices());
        btnCancel.addActionListener(e -> cancelBooking());
        btnRefresh.addActionListener(e -> loadData());
        
        buttonPanel.add(btnConfirm);
        buttonPanel.add(btnCheckIn);
        buttonPanel.add(btnManageServices);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnRefresh);
        
        String[] columns = {"Mã", "Khách hàng", "Loại phòng", "Phòng đã gán", 
                           "Ngày nhận", "Ngày trả", "Số đêm", "Tổng tiền", "Trạng thái", "Ghi chú"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        add(buttonPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        
        // Lấy map loại phòng
        List<RoomType> roomTypes = roomTypeController.getAllRoomTypes();
        Map<Integer, String> roomTypeMap = roomTypes.stream()
            .collect(Collectors.toMap(RoomType::getMaLoaiPhong, RoomType::getTenLoaiPhong));
        
        List<Booking> list = bookingController.getAllBookings();
        
        for (Booking b : list) {
            // Lấy tên loại phòng
            String tenLoaiPhong = roomTypeMap.getOrDefault(b.getMaLoaiPhong(), "Không rõ");
            
            // Lấy thông tin phòng đã gán
            String roomInfo = "Chưa gán";
            if (b.getTrangThai().equals("Confirmed") || 
                b.getTrangThai().equals("Checkin") || 
                b.getTrangThai().equals("Checkout")) {
                List<RoomBooked> rooms = roomBookedController.getRoomsByBookingId(b.getMaDatPhong());
                if (!rooms.isEmpty()) {
                    roomInfo = rooms.stream()
                        .map(RoomBooked::getSoPhong)
                        .collect(Collectors.joining(", "));
                }
            }
            
            String statusDisplay = getStatusDisplay(b.getTrangThai());
            
            tableModel.addRow(new Object[]{
                b.getMaDatPhong(), 
                b.getTenKhachHang(),
                tenLoaiPhong,  // HIỂN THỊ TÊN LOẠI PHÒNG
                roomInfo,
                b.getNgayNhanPhong(), 
                b.getNgayTraPhong(),
                b.getThoiGianLuuTru() + " đêm",
                String.format("%,d VNĐ", b.getSoTienDatPhong()),
                statusDisplay, 
                b.getGhiChu()
            });
        }
    }
    
    private String getStatusDisplay(String status) {
        switch (status) {
            case "Pending": return "⏳ Chờ xác nhận";
            case "Confirmed": return "✓ Đã xác nhận";
            case "Checkin": return "🏠 Đã nhận phòng";
            case "Checkout": return "✓ Đã trả phòng";
            case "Cancelled": return "✗ Đã hủy";
            default: return status;
        }
    }
    
    private void confirmBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn booking cần xác nhận!");
            return;
        }
        
        String status = table.getValueAt(row, 8).toString();
        if (!status.contains("Chờ xác nhận")) {
            JOptionPane.showMessageDialog(this, "Chỉ xác nhận được booking đang Pending!");
            return;
        }
        
        int maDatPhong = (int) tableModel.getValueAt(row, 0);
        
        // Lấy booking để biết loại phòng khách muốn
        Booking booking = bookingController.getBookingById(maDatPhong);
        if (booking == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin booking!");
            return;
        }
        
        // LỌC PHÒNG TRỐNG THEO ĐÚNG LOẠI PHÒNG KHÁCH CHỌN
        List<Room> availableRooms = roomController.getAvailableRoomsByType(booking.getMaLoaiPhong());
        
        if (availableRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Không còn phòng trống loại: " + tableModel.getValueAt(row, 2) + "!");
            return;
        }
        
        String[] roomOptions = availableRooms.stream()
            .map(r -> r.getSoPhong() + " - " + r.getTenLoaiPhong())
            .toArray(String[]::new);
        
        String selectedRoom = (String) JOptionPane.showInputDialog(this,
            "Khách đã chọn loại: " + tableModel.getValueAt(row, 2) + "\nChọn phòng trống để gán:",
            "Gán phòng",
            JOptionPane.QUESTION_MESSAGE, null, roomOptions, roomOptions[0]);
        
        if (selectedRoom != null) {
            String soPhong = selectedRoom.split(" - ")[0];
            int maPhong = availableRooms.stream()
                .filter(r -> r.getSoPhong().equals(soPhong))
                .findFirst().get().getMaPhong();
            
            if (bookingController.confirmBooking(maDatPhong, currentEmployeeId)) {
                roomBookedController.addRoomBooked(maDatPhong, maPhong);
                JOptionPane.showMessageDialog(this, 
                    "Xác nhận booking thành công!\nĐã gán phòng: " + soPhong);
                loadData();
            }
        }
    }
    
    private void checkIn() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn booking cần check-in!");
            return;
        }
        
        String status = table.getValueAt(row, 8).toString();
        if (!status.contains("Đã xác nhận")) {
            JOptionPane.showMessageDialog(this, "Chỉ check-in được booking đã Confirmed!");
            return;
        }
        
        int maDatPhong = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xác nhận check-in cho khách?", "Check-in", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (bookingController.checkIn(maDatPhong)) {
                JOptionPane.showMessageDialog(this, "Check-in thành công!");
                loadData();
            }
        }
    }
    
    private void manageServices() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn booking!");
            return;
        }
        
        String status = table.getValueAt(row, 8).toString();
        if (!status.contains("Đã nhận phòng")) {
            JOptionPane.showMessageDialog(this, 
                "Chỉ thêm dịch vụ cho booking đã Check-in!\nTrạng thái hiện tại: " + status);
            return;
        }
        
        int maDatPhong = (int) tableModel.getValueAt(row, 0);
        String guestName = tableModel.getValueAt(row, 1).toString();
        String roomNumber = tableModel.getValueAt(row, 3).toString();
        
        new ServiceUsedView(maDatPhong, guestName, roomNumber).setVisible(true);
    }
    
    private void cancelBooking() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn booking cần hủy!");
            return;
        }
        
        int maDatPhong = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xác nhận hủy booking?", "Hủy booking", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (bookingController.cancelBooking(maDatPhong)) {
                JOptionPane.showMessageDialog(this, "Hủy booking thành công!");
                loadData();
            }
        }
    }
}