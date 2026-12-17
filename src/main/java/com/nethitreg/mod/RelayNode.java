package com.nethitreg.mod;
public class RelayNode {
    public String name, host, user, pass;
    public int port;
    public transient volatile long ping = -1;
    public RelayNode(String name, String host, int port, String user, String pass) {
        this.name = name; this.host = host; this.port = port; this.user = user; this.pass = pass;
    }
    public boolean isDirect() { return host == null || host.isEmpty(); }
}
