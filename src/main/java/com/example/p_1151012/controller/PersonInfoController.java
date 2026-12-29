package com.example.p_1151012.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.p_1151012.dto.CreatePersonInfoRequest;
import com.example.p_1151012.dto.ServiceResponse;
import com.example.p_1151012.dto.UpdatePersonInfoRequest;
import com.example.p_1151012.entity.PersonInfo;
import com.example.p_1151012.service.PersonInfoService;

import jakarta.validation.Valid;

/**
 * 標註 @RestController：宣告為 REST API 控制器，方法回傳值會自動轉為 JSON 寫入回應主體。
 * 標註 @RequestMapping("/api/person-info")：統一設定此控制器所有端點的前置路徑。
 */
@RestController
@RequestMapping("/api/person-info")
public class PersonInfoController {

	private final PersonInfoService personInfoService;

	// 建構子注入 PersonInfoService（Spring 單一建構子時可省略 @Autowired）
	public PersonInfoController(PersonInfoService personInfoService) {
		this.personInfoService = personInfoService;
	}

	/**
	 * @PostMapping：處理 HTTP POST /api/person-info/create 請求，用於建立 1 ~ 多筆個人資訊。
	 * @RequestBody：將請求主體的 JSON 轉為 CreatePersonInfoRequest 物件。
	 * @Valid：觸發 CreatePersonInfoRequest 及其巢狀物件（@Valid List<PersonInfo>）的 Bean
	 *           Validation 驗證； 若驗證失敗會拋出 MethodArgumentNotValidException，由
	 *           GlobalExceptionHandler 統一處理。
	 */
	// 呼叫 API 的 URL: http://localhost:8080/api/person-info/create
	@PostMapping("/create")
	public ResponseEntity<ServiceResponse<List<PersonInfo>>> createPersonInfos(
			@Valid @RequestBody CreatePersonInfoRequest request) {
		ServiceResponse<List<PersonInfo>> response = personInfoService.createPersonInfos(request);
		return ResponseEntity.status(response.getStatusCode()).body(response);
	}

	/**
	 * @RequestBody：將請求主體的 JSON 轉為 UpdatePersonInfoRequest 物件。
	 * @Valid：觸發 UpdatePersonInfoRequest 欄位的 Bean Validation 驗證； 驗證失敗時會拋出
	 *           MethodArgumentNotValidException。
	 */
	// 呼叫 API 的 URL: http://localhost:8080/api/person-info/update
	@PostMapping("/update")
	public ResponseEntity<ServiceResponse<PersonInfo>> updateById(//
			@Valid @RequestBody UpdatePersonInfoRequest request) {
		ServiceResponse<PersonInfo> response = personInfoService.updateById(request);
		return ResponseEntity.status(response.getStatusCode()).body(response);
	}

	/**
	 * @GetMapping：處理 HTTP GET /api/person-info 請求，取得所有個人資訊。
	 */
	// 呼叫 API 的 URL: http://localhost:8080/api/person-info
	@GetMapping
	public ResponseEntity<ServiceResponse<List<PersonInfo>>> getAll() {
		ServiceResponse<List<PersonInfo>> response = personInfoService.getAll();
		return ResponseEntity.status(response.getStatusCode()).body(response);
	}

	/**
	 * @GetMapping("/{id}")：處理 HTTP GET /api/person-info/{id} 請求。
	 * 
	 * @PathVariable：從網址路徑取出 {id} 的值並傳入方法參數 id。
	 */
	// 呼叫 API 的 URL: http://localhost:8080/api/person-info/{id}
	// 範例: http://localhost:8080/api/person-info/A01
	@GetMapping("/{id}")
	public ResponseEntity<ServiceResponse<PersonInfo>> getById(@PathVariable("id") String id) {
		ServiceResponse<PersonInfo> response = personInfoService.getById(id);
		return ResponseEntity.status(response.getStatusCode()).body(response);
	}

	/**
	 * @GetMapping("/age-greater-than")：處理 HTTP GET
	 * /api/person-info/age-greater-than?age=20 請求。
	 * 
	 * @RequestParam：從查詢參數（例如 ?age=20）取出 age 值並傳入方法參數 age。
	 */
	// 呼叫 API 的 URL:
	// http://localhost:8080/api/person-info/age-greater-than?age={age}
	// 範例: http://localhost:8080/api/person-info/age-greater-than?age=20
	@GetMapping("/age-greater-than")
	public ResponseEntity<ServiceResponse<List<PersonInfo>>> getByAgeGreaterThan(@RequestParam("age") int age) {
		ServiceResponse<List<PersonInfo>> response = personInfoService.getByAgeGreaterThan(age);
		return ResponseEntity.status(response.getStatusCode()).body(response);
	}
}