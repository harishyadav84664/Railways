package railway;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final RailwayService service=new RailwayService();
    private final JTextField username=new JTextField(18);
    private final JPasswordField password=new JPasswordField(18);

    public LoginFrame(){
        setTitle("Railway Reservation - Login");setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440,310);setLocationRelativeTo(null);setResizable(false);
        JPanel root=new JPanel(new BorderLayout(12,12));root.setBorder(BorderFactory.createEmptyBorder(25,32,25,32));
        root.setBackground(new Color(242,247,252));
        JLabel title=new JLabel("RAILWAY RESERVATION",SwingConstants.CENTER);
        title.setFont(new Font("SansSerif",Font.BOLD,22));title.setForeground(new Color(25,65,110));root.add(title,BorderLayout.NORTH);
        JPanel form=new JPanel(new GridLayout(2,2,10,14));form.setOpaque(false);
        form.add(new JLabel("Username"));form.add(username);form.add(new JLabel("Password"));form.add(password);root.add(form,BorderLayout.CENTER);
        JButton login=new JButton("Login"),register=new JButton("Create account");
        login.addActionListener(e->login());register.addActionListener(e->new RegisterFrame(this).setVisible(true));
        JPanel buttons=new JPanel();buttons.setOpaque(false);buttons.add(login);buttons.add(register);root.add(buttons,BorderLayout.SOUTH);
        setContentPane(root);getRootPane().setDefaultButton(login);
    }
    private void login(){
        try{User u=service.login(username.getText(),new String(password.getPassword()));
            if(u==null){JOptionPane.showMessageDialog(this,"Invalid username or password.");return;}
            dispose();new DashboardFrame(u).setVisible(true);
        }catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Login error",JOptionPane.ERROR_MESSAGE);}
    }
}
