package br.com.corteAqui.backend.utils.email;

import br.com.corteAqui.backend.utils.leitor.Leitor;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMailMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EnviadorEmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
     private String remetente;

    public void enviarEmail(String emailDestinatario, String assunto, String textoEmail) {
        try {
            SimpleMailMessage mensagem = new SimpleMailMessage();
            mensagem.setFrom(remetente);
            mensagem.setTo(emailDestinatario);
            mensagem.setSubject(assunto);
            mensagem.setText(textoEmail);

            javaMailSender.send(mensagem);

            System.out.println("Email enviado com sucesso.");
        } catch (Exception e) {
            System.out.println("Erro ao enviar o email: " + e.getMessage());
        }
    }


    public void enviarEmailComTampleteHtml(String emailDestinatario, String assunto, String textoCedulas) throws MessagingException, IOException {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(message, true);

            mimeMessageHelper.setFrom(remetente);
            mimeMessageHelper.setTo(emailDestinatario);
            mimeMessageHelper.setSubject(assunto);

            String template = Leitor.carregarConteudoHtml();

            template = template.replace("{{codigo}}", textoCedulas);

            mimeMessageHelper.setText(template, true);
            javaMailSender.send(message);

        } catch (Exception e) {
            System.out.println("Erro ao enviar o email: " + e.getMessage());
        }



    }
}
