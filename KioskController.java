//Local
package com.example.demo;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*", exposedHeaders = "*")
public class KioskController {
	static Map<String, Object> responseBody;
	static Map<String, Object> fullJsonData;
	static Map<String, Object> responseBody2;
	String htmlContent2 = Global_Data.s2;
	String htmlContent3 = Global_Data.s3;
	List<String> conf = new ArrayList<String>();
	static Map<String, String> LangMap;
	static Map<String, String> SchmeTypeMap;

	public static String lang;
	public static String filetype;

	String jar;
	public static int JserverJarPort;
	public static int w, h;
	public static float fontSize;
	public static String textFileDataPath;
	public static String saveTextFilesFlag;
	public static String currentTimestamp;
	public static String type = "File.txt";
	public static float lineHeight;
	public static int startPoint;
	public static boolean readTrue = false;
	public static int height_FirstPage, startPoint_FirstPage;
	public static float fontSize_FirstPage;
	public static int height_transPage, startPoint_transPage;
	public static float fontSize_transPage;
	public static Font customFont;
	public static String utfData, fontStyle;
	public static String LicenceTextPath;
	public static String publicKeyPath;
	public static String ErrorPath;

	public static Map<String, LinkedHashMap<String, String>> langmap;
	public static String alignmentFilePath;
	public static String LangConfigPath;
	public static String SchmeTypeConfigPath;

	@Value("${config.file.path}")
	public String ConfigFilePath; // reading the path from application.properties

	// Loading conf.txt File ---->>>>
	public void confFile1() {
		try {
			File path = new File(ConfigFilePath);
			FileReader f2 = new FileReader(path);
			BufferedReader read = new BufferedReader(f2);

			String line = null;
			Map<String, String> hashMap = new HashMap<String, String>();
			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				conf.add(line);
				try {
					hashMap.put(words[0], words[1]);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			jar = hashMap.get("Jar");
			JserverJarPort = Integer.parseInt(hashMap.get("JserverJarPort"));
			saveTextFilesFlag = hashMap.get("saveTextFilesFlag");
			textFileDataPath = hashMap.get("textFileDataPath");
			utfData = hashMap.get("utfdataFilePath");
			fontStyle = hashMap.get("fontStylePath");
			LicenceTextPath = hashMap.get("LicenseTextPath");
			publicKeyPath = hashMap.get("publicKeyPath");
			ErrorPath = hashMap.get("ErrorPath");
			alignmentFilePath = hashMap.get("alignmentFilePath");
			LangConfigPath = hashMap.get("LangConfigPath");
			SchmeTypeConfigPath = hashMap.get("SchmeTypeConfigPath");
			// loading other config files
			LoadSchmeType();
			LangCodeConf();
			loadLanguageAlignmemtFile();
			readTrue = true;
			read.close();
		} catch (IOException e1) {
			System.out.println("Error occured " + e1);
		}
	}

	//Uddhav Sir Code :-
	public void LoadSchmeType() {
		File path = new File(SchmeTypeConfigPath);
		FileReader f2;
		try {
			f2 = new FileReader(path);
			BufferedReader read = new BufferedReader(f2);
			String line = null;
			SchmeTypeMap = new HashMap<String, String>();
			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				SchmeTypeMap.put(words[0], words[1]);
			}
			read.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// Suraj Code :-
	public Map<String, String[]> loadConf() throws FileNotFoundException {
		File path = new File(LangConfigPath);

		FileReader f2 = new FileReader(path);
		BufferedReader read = new BufferedReader(f2);

		String line = "";
		Map<String, String[]> hashMap = new HashMap<>();
		try {
			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				hashMap.put(words[0], words[1].split("#"));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return hashMap;
	}

	public void LangCodeConf() {
		System.out.println("inside LangCodeConf");
		File path = new File(fontStyle);
		FileReader f2;
		try {
			f2 = new FileReader(path);
			BufferedReader read = new BufferedReader(f2);
			String line = null;
			LangMap = new HashMap<String, String>();
			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				LangMap.put(words[0], words[1]);
			}
			read.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void loadLanguageAlignmemtFile() {
		try {
			langmap = new LinkedHashMap<String, LinkedHashMap<String, String>>();
			langmap.put("commonParameters", getMapOfLang(alignmentFilePath + "CommonParameters.txt"));
			langmap.put("hi-IN", getMapOfLang(alignmentFilePath + "hi-IN/alignment.txt"));
			langmap.put("as-IN", getMapOfLang(alignmentFilePath + "as-IN/alignment.txt"));
			langmap.put("gu-IN", getMapOfLang(alignmentFilePath + "gu-IN/alignment.txt"));
			langmap.put("bn-IN", getMapOfLang(alignmentFilePath + "bn-IN/alignment.txt"));
			langmap.put("kan-IN", getMapOfLang(alignmentFilePath + "kan-IN/alignment.txt"));
			langmap.put("mal-IN", getMapOfLang(alignmentFilePath + "mal-IN/alignment.txt"));
			langmap.put("mar-IN", getMapOfLang(alignmentFilePath + "mar-IN/alignment.txt"));
			langmap.put("or-IN", getMapOfLang(alignmentFilePath + "or-IN/alignment.txt"));
			langmap.put("pan-IN", getMapOfLang(alignmentFilePath + "pan-IN/alignment.txt"));
			langmap.put("tam-IN", getMapOfLang(alignmentFilePath + "tam-IN/alignment.txt"));
			langmap.put("te-IN", getMapOfLang(alignmentFilePath + "te-IN/alignment.txt"));

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public LinkedHashMap<String, String> getMapOfLang(String url) {
		LinkedHashMap<String, String> tempMap = new LinkedHashMap<String, String>();
		try {
			File path = new File(url);
			FileReader f2 = new FileReader(path);
			BufferedReader read = new BufferedReader(f2);

			String line = null;
			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				try {
					tempMap.put(words[0], words[1]);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tempMap;
	}

//************************************************************************************************************************	

	@GetMapping("/")
	public String started() {
		if (readTrue != true) {
			System.out.println("configuration loading");
			confFile1();
		} else {
			System.out.println("configuration already loaded");
		}
		return "Application Started";
	}

	@GetMapping("/status")
	@ResponseBody
	public static boolean Status() {
		//// System.out.println("inside status");
		String currentDir = Paths.get("").toAbsolutePath().toString();
		System.out.println("Current working directory: " + currentDir);
		return true;
	}

	@PostMapping("/acceptData")
	public Entity acceptAlignmentData(@RequestBody Entity entity, @RequestParam("selectedLang") String selectedLang) {
		System.out.println("acceptAlignmentData called");
		if (readTrue != true) {
			System.out.println("configuration loading");
			confFile1();
		} else {
			System.out.println("configuration already loaded");
		}

		LinkedHashMap<String, String> commonParameters = new LinkedHashMap<>();
		commonParameters.put("width", String.valueOf(entity.width));
		commonParameters.put("lineHeightFirstPage", String.valueOf(entity.lineHeightFirstPage));
		commonParameters.put("lineHeightTransPage", String.valueOf(entity.lineHeightTransPage));

		LinkedHashMap<String, String> tempParameter = new LinkedHashMap<>();
		tempParameter.put("heightFirstPage", String.valueOf(entity.heightFirstPage));
		tempParameter.put("fontSizeFirstPage", String.valueOf(entity.fontSizeFirstPage));
		tempParameter.put("startPointFirstPage", String.valueOf(entity.startPointFirstPage));
		tempParameter.put("heightTransPage", String.valueOf(entity.heightTransPage));
		tempParameter.put("fontSizeTransPage", String.valueOf(entity.fontSizeTransPage));
		tempParameter.put("startPointTransPage", String.valueOf(entity.startPointTransPage));

		langmap.put("commonParameters", commonParameters);
		langmap.put(selectedLang, tempParameter);

		String parameterData = "heightFirstPage~" + String.valueOf(entity.heightFirstPage) + "\r\n"
				+ "fontSizeFirstPage~" + String.valueOf(entity.fontSizeFirstPage) + "\r\n" + "startPointFirstPage~"
				+ String.valueOf(entity.startPointFirstPage) + "\r\n" + "heightTransPage~"
				+ String.valueOf(entity.heightTransPage) + "\r\n" + "fontSizeTransPage~"
				+ String.valueOf(entity.fontSizeTransPage) + "\r\n" + "startPointTransPage~"
				+ String.valueOf(entity.startPointTransPage);

		File output = new File(alignmentFilePath + selectedLang + "/alignment.txt");
		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.UTF_8))) {
			writer.write(parameterData);
			writer.close();
		} catch (Exception e) {
		}

		File output1 = new File(alignmentFilePath + "CommonParameters.txt");
		try (BufferedWriter writer1 = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(output1), StandardCharsets.UTF_8))) {
			writer1.write("width~" + String.valueOf(entity.width) + "\r\n" + "lineHeightFirstPage~"
					+ String.valueOf(entity.lineHeightFirstPage) + "\r\n" + "lineHeightTransPage~"
					+ String.valueOf(entity.lineHeightTransPage));
			writer1.close();
		} catch (Exception e) {
		}

		System.out.println("AlignmentData Updated..!!");
		return entity;
	}

	@GetMapping("/getValues")
	public LinkedHashMap<String, String> getAlignmentValues(@RequestParam("selectedLanguage") String selectedLanguage) {
		System.out.println("inside getValues");
		if (readTrue != true) {
			System.out.println("configuration loading");
			confFile1();
		} else {
			System.out.println("configuration already loaded");
		}

		LinkedHashMap<String, String> returnedMap = new LinkedHashMap<String, String>();
		try {
			File path = new File(alignmentFilePath + selectedLanguage + "/alignment.txt");
			FileReader f2 = new FileReader(path);
			BufferedReader read = new BufferedReader(f2);
			String line = null;

			while ((line = read.readLine()) != null) {
				String[] words = line.split("~", 2);
				returnedMap.put(words[0], words[1]);
			}
			read.close();

			File path1 = new File(alignmentFilePath + "CommonParameters.txt");
			FileReader f3 = new FileReader(path1);
			BufferedReader read1 = new BufferedReader(f3);
			String line1 = null;

			while ((line1 = read1.readLine()) != null) {
				String[] words = line1.split("~", 2);
				returnedMap.put(words[0], words[1]);
			}
			read1.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnedMap;
	}
//************************************************************************************************************************	

//epson and technocraft - text to bmp without translation
	@PostMapping("/txtTobmp")
	public ResponseEntity<byte[]> uploadFile(@RequestParam("file") MultipartFile file,
			@RequestParam(name = "fontName", required = false) String fontName,
			@RequestParam(name = "langCode", required = false) String langCode,
			@RequestParam("font_Size") float font_Size) {

		System.out.println("textFile to BMP selected..!!");

		String fullData = "";
		String languageFontPath;
		int y_startpoint = 0;
		if (readTrue != true) {
			System.out.println("configuration loading");
			confFile1();
		} else {
			System.out.println("configuration already loaded");
		}

		if (fontName == null) {
			languageFontPath = LangMap.get("en-IN_" + langCode);
		} else {
			langCode = fontName;
			languageFontPath = LangMap.get("en-IN_" + fontName);
		}

		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
			StringBuilder fileContent = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				fileContent.append(line).append("\n");
			}

			String fileDataPath = utfData;			
            
			File output = new File(fileDataPath);
			try (BufferedWriter writer = new BufferedWriter(
					new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.UTF_8))) {
				writer.write(fileContent.toString());
				writer.close();
			} catch (Exception e) {
			}

			try (FileInputStream fis = new FileInputStream(fileDataPath);

					InputStreamReader isr = new InputStreamReader(fis, "UTF-8")) {

				// Check for BOM at the beginning of the file
				byte[] bom = new byte[3];
				if (fis.read(bom) != -1) {
					if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
					} else {
						fis.skip(-3);
					}
				}
				try (BufferedReader br = new BufferedReader(isr)) {
					StringBuilder fileContents = new StringBuilder();
					String lines1;
					// Read the file line by line
					while ((lines1 = br.readLine()) != null) {
						fileContents.append(lines1).append("\n");
					}
					fullData = fileContents.toString();
				} catch (Exception e) {
					e.printStackTrace();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (IOException e) {
			System.err.println("An error occurred while reading the file: " + e.getMessage());
		}

		w = Integer.parseInt(langmap.get("commonParameters").get("width"));

		if ((fullData.contains("Customer ID") && fullData.contains("Customer name"))
				|| (fullData.contains("ग्राहक आईडी") && fullData.contains("ग्राहक नाम")) // hin
				|| (fullData.contains("ग्राहक आयडी") && fullData.contains("ग्राहकनाव")&& fullData.contains("ग्राहकाचे नाव")) // mar
				|| (fullData.contains("গ্ৰাহকৰ আইডি") && fullData.contains("গ্ৰাহকৰ নাম")) // as
				|| ((fullData.contains("গ্রাহক আইডি") && fullData.contains("ক্রেতার নাম"))
						|| (fullData.contains("গ্রাহক আইডি") && fullData.contains("গ্রাহকের নাম")&& fullData.contains("গ্রাহকআইডি")&& fullData.contains("গ্রাহকনাম"))) // bn
				|| ((fullData.contains("ગ્રાહક આઈડી") && fullData.contains("ગ્રાહકનું નામ"))
						|| (fullData.contains("ગ્રાહક આઈડી") && fullData.contains("ગ્રાહક નું નામ"))) // gu
				|| (fullData.contains("ಗ್ರಾಹಕ ಐಡಿ") && fullData.contains("ಗ್ರಾಹಕ ಹೆಸರು")) // kan
				|| (fullData.contains("ഉപഭോക്തൃ ഐഡി") && fullData.contains("ഉപഭോക്താവിന്റെ പേര്")) // mal
				|| (fullData.contains("ଗ୍ରାହକ ଆଇଡି") && fullData.contains("ଗ୍ରାହକଙ୍କ ନାମ")) // or
				|| (fullData.contains("ਗਾਹਕ ਆਈਡੀ") && fullData.contains("ਗਾਹਕ ਦਾ ਨਾਮ")) // pun
				|| (fullData.contains("வாடிக்கையாளர் ஐடி") && fullData.contains("வாடிக்கையாளர் பெயர்")) // tam
				|| (fullData.contains("కస్టమర్ ఐడి") && fullData.contains("కస్టమర్ పేరు")) // te
		) {
			System.out.println("First Page : " + langCode);

			h = Integer.parseInt(langmap.get(langCode).get("heightFirstPage"));
			fontSize = Float.parseFloat(langmap.get(langCode).get("fontSizeFirstPage"));
			startPoint = Integer.parseInt(langmap.get(langCode).get("startPointFirstPage"));
			lineHeight = Float.parseFloat(langmap.get("commonParameters").get("lineHeightFirstPage"));
			System.out.println("height : " + h + "\nfontSize : " + fontSize + "\nstartPoint : " + startPoint
					+ "\nlineHeight : " + lineHeight);

		} else {
			System.out.println("trans Page : " + langCode);
			h = Integer.parseInt(langmap.get(langCode).get("heightTransPage"));
			fontSize = Float.parseFloat(langmap.get(langCode).get("fontSizeTransPage"));
			startPoint = Integer.parseInt(langmap.get(langCode).get("startPointTransPage"));
			lineHeight = Float.parseFloat(langmap.get("commonParameters").get("lineHeightTransPage"));
			System.out.println("height : " + h + "\nfontSize : " + fontSize + "\nstartPoint : " + startPoint
					+ "\nlineHeight : " + lineHeight);
		}
//		try {
//			Map<String, String[]> langConfig = loadConf();
//			String[] keywords = langConfig.get(langCode);
//			boolean langCodeFlag = false;
//
//			if (keywords != null && keywords.length >= 2) {
//			    for (int i = 0; i < keywords.length - 1; i++) {
//			        for (int j = i + 1; j < keywords.length; j++) {
//			            if (fullData.contains(keywords[i]) && fullData.contains(keywords[j])) {
//			                langCodeFlag = true;
//			                break; 
//			            }
//			        }
//			        if (langCodeFlag) {
//			            break; 
//			        }
//			    }
//			}
//
//			if (langCodeFlag) {
//				System.out.println("First Page : " + langCode);
//				h = Integer.parseInt(langmap.get(langCode).get("heightFirstPage"));
//				fontSize = Float.parseFloat(langmap.get(langCode).get("fontSizeFirstPage"));
//				startPoint = Integer.parseInt(langmap.get(langCode).get("startPointFirstPage"));
//				lineHeight = Float.parseFloat(langmap.get("commonParameters").get("lineHeightFirstPage"));
//				System.out.println("height : " + h + "\nfontSize : " + fontSize + "\nstartPoint : " + startPoint
//						+ "\nlineHeight : " + lineHeight);
//
//			} else {
//				System.out.println("trans Page : " + langCode);
//				h = Integer.parseInt(langmap.get(langCode).get("heightTransPage"));
//				fontSize = Float.parseFloat(langmap.get(langCode).get("fontSizeTransPage"));
//				startPoint = Integer.parseInt(langmap.get(langCode).get("startPointTransPage"));
//				lineHeight = Float.parseFloat(langmap.get("commonParameters").get("lineHeightTransPage"));
//				System.out.println("height : " + h + "\nfontSize : " + fontSize + "\nstartPoint : " + startPoint
//						+ "\nlineHeight : " + lineHeight);
//			}
//		} catch (FileNotFoundException e) {
//			e.printStackTrace();
//		}
		
		y_startpoint = startPoint;

//		for (int i = 0; i < startPoint; i++) {
//		fullData = fullData.replaceFirst("\n", "");
//	}
		if (saveTextFilesFlag.equals("T")) {
			try {
				Date date = new Date();
				SimpleDateFormat fr = new SimpleDateFormat("yyyy-MM-dd_hh'h'_mm'm'_ss's'");
				currentTimestamp = fr.format(date);
				File fileData = new File(textFileDataPath + currentTimestamp + "_FileData.txt");
				OutputStreamWriter char_output2 = new OutputStreamWriter(new FileOutputStream(fileData, true),
						StandardCharsets.UTF_8);
				char_output2.write(fullData);
				char_output2.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		// changes done in 18 June 25 to return byte array without saving the image file
		// locally
		try {
			byte[] transBmpBytes = writeTextToBmp(fullData, languageFontPath, fontSize, y_startpoint);

			// sending direct response as byte array to the postman without saving the image
			// file
			HttpHeaders headers = new HttpHeaders();
			headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BMP_Image.bmp");
			headers.add(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
			headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(transBmpBytes.length));

			return ResponseEntity.ok().headers(headers).body(transBmpBytes);
		}

		catch (IOException e) {
			e.printStackTrace();
			Path path1 = Paths.get(ErrorPath);
			FileSystemResource fileResource1 = new FileSystemResource(path1.toFile());
			byte[] InvalidLicenceBytes;
			try {
				InvalidLicenceBytes = fileResource1.getContentAsByteArray();
				HttpHeaders headers = new HttpHeaders();
				headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=InvalidLicence.png");
				headers.add(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
				headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(InvalidLicenceBytes.length));

				return ResponseEntity.ok().headers(headers).body(InvalidLicenceBytes);
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}
		return null;
	}

	public static byte[] writeTextToBmp(String text, String fontName, float font_Size, int y_startpoint)
			throws IOException {

		String fontPath = fontName;
		File fontFile = new File(fontPath); // Change this to your font path
		try {
			customFont = Font.createFont(Font.PLAIN, fontFile).deriveFont(font_Size);
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		}

		// For System Path
//		 Font systemFont = new Font(fontName, Font.PLAIN, (int) font_Size);

		int width = w;
		int height = h;

		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);
		Graphics2D g2d = image.createGraphics();

		// Set background color and text color
		g2d.setColor(Color.WHITE);
		g2d.fillRect(0, 0, width, height);
		g2d.setColor(Color.BLACK);

		g2d.setFont(customFont); // customFont by path
//		g2d.setFont(systemFont); // to set System path

		// Draw the text
		int x = 10;
		int y = y_startpoint;

//		System.out.println("y starts : " + y);
//		for (String line : text.split("\n")) {
//			g2d.drawString(line, x, y); 
//			y += g2d.getFontMetrics().getHeight() + lineHeight;
//		}

		for (String line : text.split("\n")) {
			g2d.drawString(line, x, y);
			y += lineHeight; // changes done on 18 June 25
		}

//		System.out.println("y ends : " + y);
		g2d.dispose();

		byte[] transBmpBytes = ClientHandler.printBMP(image, y);

		return transBmpBytes;
	}

//***************************************************************************************************************************

//technocraft - Json to Json required	
	@PostMapping("/process1")
	public ResponseEntity<Object> processJson1(@RequestBody LinkedHashMap<String, Object> jsonData,
			@RequestParam("language") String language, @RequestParam("file") String file_type,
			HttpServletRequest request) {
		System.out.println("Inside Process");
		lang = language;
		String clientIp = request.getRemoteAddr();
		if (readTrue != true) {
			System.out.println("configuration loading");
			confFile1();
		} else {
			System.out.println("configuration already loaded");
		}

		// to save the json request as a String
		if (saveTextFilesFlag.equals("T")) {
			try {
				JSONObject json = new JSONObject(jsonData);
				Date date = new Date();
				SimpleDateFormat fr = new SimpleDateFormat("yyyy-MM-dd_hh'h'_mm'm'_ss's'");
				currentTimestamp = fr.format(date);
				File fileData = new File(textFileDataPath + currentTimestamp + "_jsonData.txt");
				OutputStreamWriter char_output2 = new OutputStreamWriter(new FileOutputStream(fileData, true),
						StandardCharsets.UTF_8);
				char_output2.write("clientIp : " + clientIp);
				char_output2.write(json.toString());
//				System.out.println("Json : " + json.toString());
				char_output2.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		fullJsonData = jsonData;
		responseBody = (Map<String, Object>) jsonData.get("responseBody");

		filetype = file_type;

		htmlContent2 = Global_Data.s2; // Re-Initialising htmlContent3 for Multi Languages

		if (filetype.equals("json")) {
			replace_JSON(responseBody); // send the json to JServer

			if (responseBody.containsKey("accountInformation")) {
				Map<String, Object> accountInformation = (Map<String, Object>) responseBody.get("accountInformation");

				List<String> keysList = new ArrayList<>();
				for (String key : accountInformation.keySet()) {
					keysList.add(key);
					keysList.add((String) accountInformation.get(key));
				}

				Map<String, String> translationMap = createTranslationMapFromKeysList(keysList);

//				Map<String, Object> translatedResponseBody = replaceKeys(responseBody, translationMap);

				Map<String, Object> updatedResponceBody = updatedResponce(responseBody, translationMap);
//				            System.out.println("translatedResponseBody : "+translatedResponseBody);

				Map<String, Object> finalResponse = new LinkedHashMap<>(); // Using LinkedHashMap to preserve insertion
																			// order
//							finalResponse.put("responseBody", translatedResponseBody);
				finalResponse.put("responseBody", updatedResponceBody);
				ClientHandler.fullres = "";

				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
						.header(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8").body(finalResponse);

			} else if (responseBody.containsKey("transactionDetails")) {
				Map<String, Object> transactionDetails1 = (Map<String, Object>) responseBody.get("transactionDetails");
				List<Map<String, Object>> transactionList = (List<Map<String, Object>>) transactionDetails1
						.get("transactionList");
				List<String> keysList = new ArrayList<>();

//							Map<String, String> transactionListMap = new LinkedHashMap<String, String>();
//							for (Map<String, Object> map : transactionList) {
//								
//							}
				// Iterate through transactionList to collect all keys and values
				for (Map<String, Object> trans : transactionList) {
					// keysList.addAll(trans.keySet());

					for (Object value : trans.values()) {
						if (value != null) {
							keysList.add(value.toString());
						}
					}
				}

				Map<String, String> translationMap = createTranslationMapFromKeysList(keysList);

//				Map<String, Object> translatedResponseBody = replaceKeys(responseBody, translationMap);

				Map<String, Object> finalResponse = new LinkedHashMap<>(); // Using LinkedHashMap to preserve insertion
																			// order
				finalResponse.put("responseBody", translationMap.get("jsondata"));

				ClientHandler.fullres = ClientHandler.fullres.replaceAll("=,", "=0,").replaceAll(", \\{", ", ");

				List<Map> listMap = new LinkedList();
				String listdata = ClientHandler.fullres.substring(ClientHandler.fullres.lastIndexOf("["),
						ClientHandler.fullres.lastIndexOf("]") + 1);

				String[] splited = listdata.split(",\\s(?=[a-zA-Z])");
				Map<String, String> MapList = new LinkedHashMap();

				boolean st = true;
				for (String x : splited) {
					st = false;
					String key = x.split("=")[0];
					String value = x.split("=")[1];
					if (key.contains("{"))
						key = key.substring(key.indexOf("{") + 1);
					if (value.contains("}"))
						value = value.substring(0, value.indexOf("}"));
					MapList.put(key, value);
					if (x.split("=")[0].contains("closingBalnce")) {
						if (MapList.containsKey("chequeNumber")) {
							if (MapList.get("chequeNumber").equals("0")) {
								MapList.replace("chequeNumber", "");
							}
						}
						listMap.add(new LinkedHashMap(MapList));
						MapList.clear();
					}
				}

				((Map<String, Object>) ((Map<String, Object>) jsonData.get("responseBody")).get("transactionDetails"))
						.put("transactionList", listMap);

				ClientHandler.fullres = "";

				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
						.header(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8").body(jsonData);
			}
		}
		return null;
	}

	public void replace_JSON(Map<String, Object> Information) {
		if (responseBody.containsKey("accountInformation")) {
//			SchmeTypeMap.forEach((k,v)->System.out.println("key is "+k + " value is "+v));		

			Map<String, Object> accountInformation = (Map<String, Object>) responseBody.get("accountInformation");

			String schemeType = accountInformation.get("schmeType").toString();
			if (SchmeTypeMap.containsKey(schemeType)) {
				accountInformation.replace("schmeType", schemeType, SchmeTypeMap.get(schemeType));
			}

			/*
			 * if (accountInformation.get("schmeType").equals("SBA")) {
			 * accountInformation.replace("schmeType", "SBA", "Savings Account"); } else if
			 * (accountInformation.get("schmeType").equals("CAA")) {
			 * accountInformation.replace("schmeType", "CAA", "Current Account"); } else if
			 * (accountInformation.get("schmeType").equals("ODA")) {
			 * accountInformation.replace("schmeType", "ODA", "OverDraft Account"); } else
			 * if (accountInformation.get("schmeType").equals("TDA")) {
			 * accountInformation.replace("schmeType", "TDA", "Term Deposit Account"); }else
			 * if (accountInformation.get("schmeType").equals("BIA")) {
			 * accountInformation.replace("schmeType", "BIA", "INLAND BILLS"); }else if
			 * (accountInformation.get("schmeType").equals("CCA")) {
			 * accountInformation.replace("schmeType", "CCA", "CASH CREDIT Account"); }else
			 * if (accountInformation.get("schmeType").equals("DDA")) {
			 * accountInformation.replace("schmeType", "DDA", "DEMAND DRAFT Account"); }else
			 * if (accountInformation.get("schmeType").equals("FBA")) {
			 * accountInformation.replace("schmeType", "FBA", "FOREIGN BILLS Account");
			 * }else if (accountInformation.get("schmeType").equals("HOC")) {
			 * accountInformation.replace("schmeType", "HOC", "HOC SCHEME TYPE"); }else if
			 * (accountInformation.get("schmeType").equals("LAA")) {
			 * accountInformation.replace("schmeType", "LAA", "LOANS Account"); }else if
			 * (accountInformation.get("schmeType").equals("OAB")) {
			 * accountInformation.replace("schmeType", "OAB", "OFFICE ACC BASIC"); }else if
			 * (accountInformation.get("schmeType").equals("OAD")) {
			 * accountInformation.replace("schmeType", "OAD", "OFFICE ACC DUMMY"); }else if
			 * (accountInformation.get("schmeType").equals("OAP")) {
			 * accountInformation.replace("schmeType", "OAP", "OFFICE ACC POINTING"); }else
			 * if (accountInformation.get("schmeType").equals("OSP")) {
			 * accountInformation.replace("schmeType", "OSP", "OFFICE SYSTEM POINTING");
			 * }else if (accountInformation.get("schmeType").equals("PCA")) {
			 * accountInformation.replace("schmeType", "PCA", "PACKING CREDITS Account");
			 * }else if (accountInformation.get("schmeType").equals("TUA")) {
			 * accountInformation.replace("schmeType", "TUA", "TOP UP DEPOSIT Account"); }
			 */

			List<String> keysList = new ArrayList<>();

			for (String key : accountInformation.keySet()) {

				keysList.add(key);
				keysList.add((String) accountInformation.get(key));
			}

			StringBuilder keysBuilder = new StringBuilder();
			for (String key : keysList) {
				keysBuilder.append(key).append("\n");
			}

			String keysContent = keysBuilder.toString();
			htmlContent2 = Global_Data.s2.replace("hi-IN", lang);
			htmlContent2 = htmlContent2.replace("Account_Details.html", type);
			htmlContent2 = htmlContent2.replace("SSPL~text/html", "SSPL~SSPL-text");
			htmlContent2 = htmlContent2.substring(0, htmlContent2.lastIndexOf("~"));

			htmlContent2 = htmlContent2 + "~\n" + keysContent;
			Global_Data.parsedata = htmlContent2;
			System.out.println("caalling clientHandler");
			ClientHandler clientHandler = new ClientHandler();
			clientHandler.start();
			System.out.println("returning from Jserver");
		} else if (responseBody.containsKey("transactionDetails")) {
			Map<String, Object> transactionDetails1 = (Map<String, Object>) responseBody.get("transactionDetails");
			List<Map<String, Object>> transactionList = (List<Map<String, Object>>) transactionDetails1
					.get("transactionList");
			List<String> keysList = new ArrayList<>();

			// Iterate through transactionList to collect all keys and values
			for (Map<String, Object> trans : transactionList) {
//        	    keysList.addAll(trans.keySet());

				if (trans.containsKey("perticulars")) { // changes done in 20 jun 25 replacing ", " with ","
					if (trans.get("perticulars").toString().contains(", ")) {
						String perticular = (String) trans.get("perticulars");
						perticular = perticular.replace(", ", ",");
						trans.put("perticulars", perticular);
					}
				}

				for (Object value : trans.values()) {
					if (value != null) {
						keysList.add(value.toString());
					}
				}
			}
			StringBuilder htmlContentBuilder = new StringBuilder();
			for (String item : keysList) {
				htmlContentBuilder.append(item).append("\n");
			}
			String htmlContent3 = Global_Data.s3.replace("hi-IN", lang);

			htmlContent3 = htmlContent3.replace("Account_Details.html", type);
			htmlContent3 = htmlContent3.replace("SSPL~text/html", "SSPL~javascript");
			htmlContent3 = htmlContent3.substring(0, htmlContent3.lastIndexOf("~"));

			htmlContent3 = htmlContent3 + "~\n" + fullJsonData.toString().trim();
			Global_Data.parsedata = htmlContent3;

			ClientHandler clientHandler = new ClientHandler();
			clientHandler.start();
		}
	}

	private Map<String, Object> updatedResponce(Map<String, Object> originalMap, Map<String, String> translationMap) {
		Map<String, Object> accountInformation = (Map<String, Object>) responseBody.get("accountInformation");

		String[] s = new String[2];
		Map<String, Object> translated = new LinkedHashMap();

		for (String key : accountInformation.keySet()) {
			s[0] = translationMap.get(key);
			s[1] = translationMap.get(accountInformation.get(key));
			translated.put(key, s.clone());

			if (originalMap.containsKey("accountInformation")) {
				originalMap.replace("accountInformation", translated);
			}
		}
		return originalMap;
	}

	private Map<String, String> createTranslationMapFromKeysList(List<String> keysList) {
	    Map<String, String> translationMap = new LinkedHashMap<>();

	    String fullJsonResponce = ClientHandler.fullres;
	    String[] translations = fullJsonResponce.split("\n");

//	    System.out.println("***********************************************************");

	    // Ensure responseBody is defined and not null (assuming it's a Map)
	    if (responseBody != null && responseBody.containsKey("accountInformation")) {
	        int maxIndex = Math.min(keysList.size(), translations.length - 1); 
	        for (int i = 0; i < maxIndex; i++) {
	            String key = keysList.get(i).trim();
	            String value = translations[i + 1].trim(); // i+1 is safe due to (length - 1) above

//	            System.out.println("keyList : " + key);
//	            System.out.println("translations : " + value);

	            translationMap.put(key, value);
	        }
//	        System.out.println("***********************************************************");

	    } else if (responseBody != null && responseBody.containsKey("transactionDetails")) {
	        translationMap.put("jsondata", fullJsonResponce);
	        return translationMap;
	    }

	    return translationMap;
	}
}