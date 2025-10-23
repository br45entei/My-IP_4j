/*******************************************************************************
 * 
 * Copyright © 2025 Brian Reid (br45entei@gmail.com)
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 * 
 *******************************************************************************/
package com.gmail.br45entei.io.myIP.api;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Arrays;

/** @author Brian Reid &lt;br45entei&#064;gmail.com&gt; */
public class MyIP {
	
	private static final boolean DEBUG = System.getProperty(MethodHandles.lookup().lookupClass().getName().concat(".DEBUG"), "false").equalsIgnoreCase("true");
	
	protected static final String APPLICATION_NAME = "My-IP_4j";
	protected static final String VERSION = "1.0";
	protected static final String USER_AGENT = APPLICATION_NAME.concat("/").concat(VERSION).concat(" (").concat(System.getProperty("java.vm.name")).concat("/").concat(System.getProperty("java.version")).concat(")");
	
	/** Reads a line of text from the provided input stream using the specified charset to decode the data.<br>
	 * If the stream has reached EOS and this method did not read any data, <code><b>null</b></code> is returned.
	 * 
	 * @param in The input stream to read from
	 * @param trim Whether or not a trailing carriage return should be removed if present
	 * @param charset The character set to use when decoding the data
	 * @return The resulting line of text
	 * @throws IOException If an I/O error occurs while reading from the stream */
	private static String readLine(InputStream in, boolean trim, Charset charset) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		int read;
		while((read = in.read()) != -1) {
			if(read == '\n') {
				break;
			}
			baos.write(read);
		}
		if(baos.size() == 0 && read == -1) {
			return null;
		}
		byte[] data = baos.toByteArray();
		String line = new String(data, 0, data.length, charset);
		if(trim && line.endsWith("\r")) {
			line = line.substring(0, line.length() - 1);
		}
		return line;
	}
	
	protected static String lineOf(char c, int length) {
		char[] array = new char[length];
		Arrays.fill(array, c);
		return new String(array);
	}
	
	/** Fetches this device's external IP information from <code>https://api.my-ip.io/v2/ip.txt</code>.
	 *
	 * @return The parsed results
	 * @throws IOException If an I/O error occurs while communicating with the API server
	 * @throws UnsupportedOperationException If an unsupported operation must be performed in order to parse the results (Presently, this is
	 *             only thrown if the API server specifies any MIME type other than &quot;text/plain&quot;) */
	public static MyIP getMyIP() throws IOException, UnsupportedOperationException {
		HttpURLConnection.setFollowRedirects(true);
		URL url = new URL("https://api.my-ip.io/v2/ip.txt");
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		try {
			conn.setRequestProperty("User-Agent", USER_AGENT);
			conn.setRequestProperty("Connection", "close");
			conn.connect();
			
			int responseCode = conn.getResponseCode();
			if(responseCode != HttpURLConnection.HTTP_OK) {
				throw new IOException("Failed to fetch IP information: Server returned response code ".concat(Integer.toString(responseCode)));
			}
			boolean success = false;
			String ip = null;
			String type = null;
			Country country = null;
			String region = null;
			String city = null;
			Location location = null;
			String timeZone = null;
			ASN asn = null;
			
			int contentLength = conn.getContentLength();
			if(contentLength > 0) {
				String contentType = conn.getContentType();
				if(contentType == null || contentType.trim().isEmpty()) {
					contentType = "text/plain; charset=utf-8";
				}
				String mimeType;
				Charset charset;
				int index = contentType.indexOf(';');
				if(index != -1) {
					mimeType = contentType.substring(0, index);
					String charsetName = contentType.substring(index + 1).trim();
					index = charsetName.indexOf(';');
					if(index != -1) {
						charsetName = charsetName.substring(0, index).trim();
					}
					
					try {
						charset = Charset.forName(charsetName);
					} catch(IllegalCharsetNameException | UnsupportedCharsetException ex) {
						if(DEBUG) {
							System.out.flush();
							System.err.println(" /!\\  Failed to use server-specified character set for reading response payload data to string:\r\n/___\\ ");
							ex.printStackTrace(System.err);
							System.err.flush();
						}
						charset = StandardCharsets.UTF_8;
					}
				} else {
					mimeType = contentType.trim();
					charset = StandardCharsets.UTF_8;
				}
				
				if(!mimeType.equalsIgnoreCase("text/plain")) {
					throw new UnsupportedOperationException("Server returned response payload using MIME type \"".concat(mimeType).concat("\", while I was expecting \"text/plain\"!"));
				}
				
				try(InputStream in = conn.getInputStream()) {
					int i = 0;
					String line;
					while((line = readLine(in, true, charset)) != null) {
						switch(i++) {
						case 0:
							ip = line;
							success = true;
							continue;
						case 1:
							type = line;
							continue;
						case 2:
							if(country == null) {
								country = new Country(line, null);
							} else {
								country.setCode(line);// (Should never happen)
							}
							continue;
						case 3:
							if(country == null) {
								country = new Country(null, line);// (Should never happen)
							} else {
								country.setName(line);
							}
							continue;
						case 4:
							region = line;
							continue;
						case 5:
							city = line;
							continue;
						case 6:
							if(location == null) {
								location = new Location(line, null);
							} else {
								location.setLat(line);// (Should never happen)
							}
							continue;
						case 7:
							if(location == null) {
								location = new Location(null, line);// (Should never happen)
							} else {
								location.setLon(line);
							}
							continue;
						case 8:
							timeZone = line;
							continue;
						case 9: {
							if(!line.codePoints().allMatch(Character::isDigit)) {
								throw new IOException("Invalid ASN number received: \"".concat(line).concat("\""));
							}
							int number;
							try {
								number = Integer.parseInt(line);
							} catch(NumberFormatException ex) {
								throw new IOException("Invalid ASN number received: \"".concat(line).concat("\""), ex);
							}
							if(asn == null) {
								asn = new ASN(number, null, null);
							} else {
								asn.setNumber(number);// (Should never happen)
							}
							continue;
						}
						case 10:
							if(asn == null) {
								asn = new ASN(-1, line, null);// (Should never happen)
							} else {
								asn.setName(line);
							}
							continue;
						case 11:
							if(asn == null) {
								asn = new ASN(-1, null, line);// (Should never happen)
							} else {
								asn.setNetwork(line);
							}
							continue;
						default:
							if(DEBUG) {
								System.out.flush();
								System.err.println(" /!\\  Unknown/unimplemented IP information on line ".concat(Integer.toString(i + 1)).concat(":\r\n/___\\ \"").concat(line).concat("\";"));
								System.err.flush();
							}
						}
					}
				}
			}
			
			return new MyIP(success, ip, type, country, region, city, location, timeZone, asn);
		} finally {
			conn.disconnect();
		}
	}
	
	public static void main(String[] args) {
		MyIP myIP;
		try {
			myIP = MyIP.getMyIP();
		} catch(IOException | UnsupportedOperationException ex) {
			System.out.flush();
			ex.printStackTrace(System.err);
			System.err.flush();
			return;
		}
		System.out.println(myIP);// (Prints out JSON-formatted output)
	}
	
	//======================================================================================================================================
	
	private boolean success;
	private String ip;
	private String type;
	private Country country;
	private String region;
	private String city;
	private Location location;
	private String timeZone;
	private ASN asn;
	
	public MyIP(boolean success, String ip, String type, Country country, String region, String city, Location location, String timeZone, ASN asn) {
		this.success = success;
		this.ip = ip;
		this.type = type;
		this.country = country;
		this.region = region;
		this.city = city;
		this.location = location;
		this.timeZone = timeZone;
		this.asn = asn;
	}
	
	protected MyIP() {
	}
	
	//======================================================================================================================================
	
	public boolean getSuccess() {
		return this.success;
	}
	
	protected MyIP setSuccess(boolean success) {
		this.success = success;
		return this;
	}
	
	public String getIP() {
		return this.ip;
	}
	
	protected MyIP setIP(String ip) {
		this.ip = ip;
		return this;
	}
	
	public String getType() {
		return this.type;
	}
	
	protected MyIP setType(String type) {
		this.type = type;
		return this;
	}
	
	public Country getCountry() {
		return this.country;
	}
	
	protected MyIP setCountry(Country country) {
		this.country = country;
		return this;
	}
	
	public String getRegion() {
		return this.region;
	}
	
	protected MyIP setRegion(String region) {
		this.region = region;
		return this;
	}
	
	public String getCity() {
		return this.city;
	}
	
	protected MyIP setCity(String city) {
		this.city = city;
		return this;
	}
	
	public Location getLocation() {
		return this.location;
	}
	
	protected MyIP setLocation(Location location) {
		this.location = location;
		return this;
	}
	
	public String getTimeZone() {
		return this.timeZone;
	}
	
	protected MyIP setTimeZone(String timeZone) {
		this.timeZone = timeZone;
		return this;
	}
	
	public ASN getASN() {
		return this.asn;
	}
	
	protected MyIP setASN(ASN asn) {
		this.asn = asn;
		return this;
	}
	
	public StringBuilder append(StringBuilder sb, int numTabs) {
		if(sb == null) {
			sb = new StringBuilder();
		}
		String tabs = lineOf('\t', numTabs);
		sb.append(tabs).append("{\r\n");
		sb.append(tabs).append("\t\"success\": ").append(this.success).append(",\r\n");
		sb.append(tabs).append("\t\"ip\": \"").append(this.ip).append("\",\r\n");
		sb.append(tabs).append("\t\"type\": \"").append(this.type).append("\",\r\n");
		if(this.country != null) {
			this.country.append(sb, 1).append(",\r\n");
		} else {
			sb.append(tabs).append("\t\"country\": null,\r\n");
		}
		sb.append(tabs).append("\t\"region\": \"").append(this.region).append("\",\r\n");
		sb.append(tabs).append("\t\"city\": \"").append(this.city).append("\",\r\n");
		if(this.location != null) {
			this.location.append(sb, 1).append(",\r\n");
		} else {
			sb.append(tabs).append("\t\"location\": null,\r\n");
		}
		sb.append(tabs).append("\t\"timeZone\": \"").append(this.timeZone).append("\",\r\n");
		if(this.asn != null) {
			this.asn.append(sb, 1).append("\r\n");
		} else {
			sb.append(tabs).append("\t\"asn\": null\r\n");
		}
		sb.append(tabs).append("}\r\n");
		return sb;
	}
	
	@Override
	public String toString() {
		return this.append(null, 0).toString();
	}
	
}
