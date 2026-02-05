package org.example;

/**
 * Hello world!
 *
 */
public class Server
{
    public static void main( String[] args )
    {
        System.out.println( "Hello World!" );
        TcpServer.run(9001);
    }
}
