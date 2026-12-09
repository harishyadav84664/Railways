package railway;
import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JDialog {
    public RegisterFrame(JFrame owner){
        super(owner,"Create account",true);
        JTextField username=new JTextField(18);JPasswordField password=new JPasswordField(18),confirm=new JPasswordField(18);
        JPanel form=new JPanel(new GridLayout(3,2,8,12));form.setBorder(BorderFactory.createEmptyBorder(20,20,12,20));
        form.add(new JLabel("Username"));form.add(username);form.add(new JLabel("Password (6+ chars)"));form.add(password);
        form.add(new JLabel("Confirm password"));form.add(confirm);
        JButton create=new JButton("Register");
        create.addActionListener(e->{String p=new String(password.getPassword());
            if(!p.equals(new String(confirm.getPassword()))){JOptionPane.showMessageDialog(this,"Passwords do not match.");return;}
            try{new RailwayService().register(username.getText(),p);JOptionPane.showMessageDialog(this,"Registration successful. Please log in.");dispose();}
            catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Registration error",JOptionPane.ERROR_MESSAGE);}
        });
        add(form,BorderLayout.CENTER);JPanel bottom=new JPanel();bottom.add(create);add(bottom,BorderLayout.SOUTH);pack();setLocationRelativeTo(owner);
    }
}
