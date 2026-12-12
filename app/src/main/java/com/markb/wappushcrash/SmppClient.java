package com.markb.wappushcrash;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SmppClient {
    private static final int BIND_TRANSMITTER = 0x00000002;
    private static final int BIND_TRANSMITTER_RESP = 0x80000002;
    private static final int SUBMIT_SM = 0x00000004;
    private static final int SUBMIT_SM_RESP = 0x80000004;
    private static final int UNBIND = 0x00000006;

    private Socket socket;
    private DataOutputStream out;
    private DataInputStream in;
    private int sequence = 1;

    public boolean connect(String host, int port, int timeoutMs) {
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            socket.setSoTimeout(timeoutMs);
            out = new DataOutputStream(socket.getOutputStream());
            in = new DataInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean bindTransmitter(String systemId, String password, String systemType) {
        try {
            byte[] body = concat(cstr(systemId), cstr(password), cstr(systemType),
                    new byte[]{0x34, 0x00, 0x00}, cstr(""));
            byte[] pdu = pdu(BIND_TRANSMITTER, 0, sequence++, body);
            out.write(pdu);
            out.flush();

            byte[] resp = recvPdu();
            int cmd = readInt(resp, 4);
            int status = readInt(resp, 8);
            return cmd == BIND_TRANSMITTER_RESP && status == 0;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean submitSm(String source, String dest, byte[] wspPayload, int destPort) {
        try {
            byte[] udh = new byte[]{
                    0x05, 0x04,
                    (byte) ((destPort >> 8) & 0xFF), (byte) (destPort & 0xFF),
                    (byte) ((9250 >> 8) & 0xFF), (byte) (9250 & 0xFF)
            };
            byte[] fullUd = concat(udh, wspPayload);

            byte[] body = concat(
                    cstr(source), new byte[]{0x05, 0x00},
                    cstr(dest), new byte[]{0x01, 0x01},
                    new byte[]{0x40, 0x00, 0x00},
                    cstr(""), cstr(""),
                    new byte[]{0x00, 0x00, 0x04, 0x00},
                    new byte[]{(byte) fullUd.length}, fullUd
            );
            byte[] pdu = pdu(SUBMIT_SM, 0, sequence++, body);
            out.write(pdu);
            out.flush();

            byte[] resp = recvPdu();
            int cmd = readInt(resp, 4);
            int status = readInt(resp, 8);
            return cmd == SUBMIT_SM_RESP && status == 0;
        } catch (IOException e) {
            return false;
        }
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                out.write(pdu(UNBIND, 0, sequence++, new byte[0]));
                out.flush();
                socket.close();
            }
        } catch (IOException ignored) {}
    }

    private byte[] recvPdu() throws IOException {
        byte[] head = new byte[4];
        in.readFully(head);
        int length = readInt(head, 0);
        byte[] body = new byte[length - 4];
        in.readFully(body);
        return concat(head, body);
    }

    private byte[] pdu(int commandId, int status, int seq, byte[] body) {
        int length = 16 + body.length;
        byte[] pdu = new byte[length];
        writeInt(pdu, 0, length);
        writeInt(pdu, 4, commandId);
        writeInt(pdu, 8, status);
        writeInt(pdu, 12, seq);
        System.arraycopy(body, 0, pdu, 16, body.length);
        return pdu;
    }

    private void writeInt(byte[] arr, int offset, int value) {
        arr[offset] = (byte) (value >> 24);
        arr[offset + 1] = (byte) (value >> 16);
        arr[offset + 2] = (byte) (value >> 8);
        arr[offset + 3] = (byte) value;
    }

    private int readInt(byte[] arr, int offset) {
        return ((arr[offset] & 0xFF) << 24) |
                ((arr[offset + 1] & 0xFF) << 16) |
                ((arr[offset + 2] & 0xFF) << 8) |
                (arr[offset + 3] & 0xFF);
    }

    private byte[] cstr(String s) {
        return (s + "\0").getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] concat(byte[]... arrays) {
        int len = 0;
        for (byte[] a : arrays) len += a.length;
        byte[] result = new byte[len];
        int pos = 0;
        for (byte[] a : arrays) {
            System.arraycopy(a, 0, result, pos, a.length);
            pos += a.length;
        }
        return result;
    }
}
