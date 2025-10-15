package com.example.demo;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import augend.demo.EncodeBMP;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

public class ClientHandler extends ChannelInboundHandlerAdapter {

	private static Channel channel;
	byte bNullArray[] = "".getBytes();
	String response = new String(bNullArray, StandardCharsets.UTF_8);
	static String fullres = "";
	static String htmlResponse = "";
	static String preText;
	private byte[] lenToRecv = new byte[4];
	private boolean flag = false;
	private int strfullLength = 0;
	private int len_To_Rec;
	
	ByteArrayOutputStream finalBAData = new ByteArrayOutputStream();


	public void start() {
		// Create an event loop group for handling client events
		EventLoopGroup workerGroup = new NioEventLoopGroup();

		try {
			// Create a Bootstrap to set up the client
			Bootstrap bootstrap = new Bootstrap();
			bootstrap.group(workerGroup).channel(NioSocketChannel.class) // Use NIO for the socket channel
					.handler(new ChannelInitializer<SocketChannel>() {
						@Override
						protected void initChannel(SocketChannel ch) {

							// Configure the pipeline of the channel
							ch.pipeline().addLast(new ClientHandler());
						}
					}).option(ChannelOption.SO_KEEPALIVE, true); // Enable TCP keep-alive

			try {
				channel = bootstrap.connect("localhost",KioskController.JserverJarPort).sync().channel();
				channel.closeFuture().sync();

			} catch (InterruptedException e) {
				e.printStackTrace();
			}

		} finally {
			workerGroup.shutdownGracefully();
		}
	}

	public void channelActive(ChannelHandlerContext ctx) throws UnsupportedEncodingException {

		String s2 = Global_Data.parsedata;
//		System.out.println("s2 : "+s2);
		byte[] byt = s2.getBytes("UTF-8");

		int respByteLen = byt.length - 10;

		byte[] byteslen = intToByteArray(respByteLen);
		ByteBuf resplen = ctx.alloc().buffer(4);
		resplen.writeBytes(byteslen);
		ctx.write(resplen);

		ByteBuf Resp1 = ctx.alloc().buffer(respByteLen);

		Resp1.writeBytes(byt);
		ctx.write(Resp1);
		ctx.flush();
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws IOException {
		ByteBuf buf = (ByteBuf) msg;
		
		response = buf.toString(StandardCharsets.UTF_8);
		strfullLength += response.getBytes("UTF-8").length;
		
		if (flag == false) {
			buf.readBytes(lenToRecv, 0, 4);
			len_To_Rec = byteArrayToInt(lenToRecv);
			flag = true;
		}

		try {
			byte[] bytes = new byte[buf.readableBytes()];
			buf.readBytes(bytes);
			finalBAData.writeBytes(bytes);
		} finally {
			buf.release();
		}
	}

	@Override
	public void channelReadComplete(ChannelHandlerContext ctx) throws UnsupportedEncodingException {

		if (strfullLength >= len_To_Rec) {
			fullres += finalBAData.toString(StandardCharsets.UTF_8);
			System.out.println("#################################################################");
			System.out.println("fullres : "+fullres);
			System.out.println("#################################################################");
			ctx.close();
			channel.close();	
		}else {
			ctx.read();
		}
	}	

	public static byte[] printBMP(BufferedImage bufferedImage, int heightAccToFirstImage) {
		BufferedImage image = bufferedImage;// for image read
		int height = heightAccToFirstImage;
		int width = image.getWidth();
		int bitsPerPixel = 1; // Bits per pixel

		StringBuilder rgbaData = new StringBuilder();
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int rgb = image.getRGB(x, y);
				int alpha = (rgb >> 24) & 0xFF; // Extract alpha channel
				int red = (rgb >> 16) & 0xFF;
				int green = (rgb >> 8) & 0xFF;
				int blue = rgb & 0xFF;
				rgbaData.append(red).append(",").append(green).append(",").append(blue).append(",").append(alpha)
						.append(",");
			}
		}
		if (rgbaData.length() > 0) {
			rgbaData.setLength(rgbaData.length() - 1); // Remove the last comma
		}
		byte[] bmpData = EncodeBMP
				.IIllIIlIllIIlIlllIIllIIIllIIIllIlIIlIIIllIIlllIIllIllIlIIlllIIlllIlIlIIlllIIlllIIIllIIllIIlIIIllIIIlllIIIllIllIIIlllIIllIllIlllIIIllIIIllIIlIlIIllIIlIIIlllIIllIIllIllIlllIIIlIIlIIIlIIllIlIIllIlllIlIIIllIIIlIIIllIIIlIlIllIIllIlIll(
						rgbaData.toString(), height, width, bitsPerPixel, KioskController.LicenceTextPath,
						KioskController.publicKeyPath);
//		try {
//			Files.write(Paths.get("Image.bmp"), bmpData);
//		} catch (IOException e) {
//			e.printStackTrace();
//		}

		return bmpData;
	}

	public static byte[] intToByteArray(int a) {
		// System.out.println("9");
		byte[] ret = new byte[4];
		ret[3] = (byte) (a & 0xFF);
		ret[2] = (byte) ((a >> 8) & 0xFF);
		ret[1] = (byte) ((a >> 16) & 0xFF);
		ret[0] = (byte) ((a >> 24) & 0xFF);
		return ret;
	}

	public static int byteArrayToInt(byte[] b) {
		return ((b[0] & 0xFF) << 24) | ((b[1] & 0xFF) << 16) | ((b[2] & 0xFF) << 8) | (b[3] & 0xFF);
	}
}
