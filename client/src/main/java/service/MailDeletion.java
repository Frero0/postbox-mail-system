package service;

import org.tinylog.Logger;
import utils.Constants;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.InetSocketAddress;

public class MailDeletion  {

    public static boolean deleteMail(String user, String mailId) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(Constants.SERVER_IP, Constants.SERVER_DELETION_PORT), 3_000);
            socket.setSoTimeout(3_000);
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out.println("DELETE#" + user + "#" + mailId);
            return "OK".equals(in.readLine());
        } catch (IOException e) {
            Logger.warn("Mail deletion failed: {}", e.getMessage());
            return false;
        }
    }
}
