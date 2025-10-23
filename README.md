# My-IP_4j
My-IP_4j is a small Java library with no dependencies which provides simple API access to api.my-ip.io for querying extended information about the running device's external IP address.

### Example code:

	import com.gmail.br45entei.io.myIP.api.MyIP;
	
	// ...
	
	public static void main(String[] args) {
		MyIP myIP;
		try {
			myIP = MyIP.getMyIP();
		} catch(IOException | UnsupportedOperationException ex) {
			System.out.flush();
			System.err.println(" /!\\  Failed to fetch external IP information:\r\n/___\\ ");
			ex.printStackTrace(System.err);
			System.err.flush();
			System.exit(-1);
			return;
		}
		System.out.println(myIP);// (Prints out JSON-formatted output)
		
		System.out.println(myIP.getIP());// (Prints out your external IP address)
		
		System.out.println(myIP.getCountry().getName());// (Prints out the name of your country)
		
		System.out.println(myIP.getLocation().getLat());// (Prints out your ISP's latitude)
		
		System.out.println(myIP.getLocation().getLon());// (Prints out your ISP's longitude)
		
		System.out.println(myIP.getASN().getNetwork());// (Prints out your ASN's network allocation block)
	}
Sample output (not an exhaustive list):

	{
		"success": true,
		"ip": "XXX.XXX.XXX.XXX",
		"type": "IPv4",
		"country": {
			"code": "XX",
			"name": "Your Country"
		},
		"region": "Your State/Province",
		"city": "Your City",
		"location": {
			"lat": 0.0000,
			"lon": 0.0000
		},
		"timeZone": "Country/City",
		"asn": {
			"number": 00000,
			"name": "YOUR_ISP-00000",
			"network": "XXX.XXX.0.0/16"
		}
	}
	
	XXX.XXX.XXX.XXX
	Your Country
	0.0000
	0.0000
	XXX.XXX.0.0/16
