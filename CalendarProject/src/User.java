import javax.swing.*;

public class User {
    public static void main(String[] args) throws Exception {
    JFrame frame = new JFrame("Calculator");
    frame.setSize(300, 150);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLayout(null); // absolute positioning
    frame.setVisible(true);
    
    // text field
    JTextField textField = new JTextField();
    textField.setBounds(20, 20, 150, 25);

    // button
    JButton button = new JButton("Click Me");
    button.setBounds(180, 20, 90, 25);

    // label
    JLabel label = new JLabel("Hello!");
    label.setBounds(20, 60, 250, 25);

    // Add components to the frame
    frame.add(textField);
    frame.add(button);
    frame.add(label);
    
    }    
}