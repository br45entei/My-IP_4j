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

/** @author Brian Reid &lt;br45entei&#064;gmail.com&gt; */
public class Country {
	
	private String code;
	private String name;
	
	public Country(String code, String name) {
		this.code = code;
		this.name = name;
	}
	
	protected Country() {
	}
	
	//======================================================================================================================================
	
	public String getCode() {
		return this.code;
	}
	
	protected Country setCode(String code) {
		this.code = code;
		return this;
	}
	
	public String getName() {
		return this.name;
	}
	
	protected Country setName(String name) {
		this.name = name;
		return this;
	}
	
	public StringBuilder append(StringBuilder sb, int numTabs) {
		String tabs = MyIP.lineOf('\t', numTabs);
		if(sb == null) {
			sb = new StringBuilder();
		}
		sb.append(tabs).append("\"country\": {\r\n");
		sb.append(tabs).append("\t\"code\": \"").append(this.code).append("\",\r\n");
		sb.append(tabs).append("\t\"name\": \"").append(this.name).append("\"\r\n");
		sb.append(tabs).append("}");
		return sb;
	}
	
	@Override
	public String toString() {
		return this.append(null, 0).toString();
	}
	
}
