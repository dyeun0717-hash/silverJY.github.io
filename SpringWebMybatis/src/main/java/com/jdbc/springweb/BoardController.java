package com.jdbc.springweb;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import com.jdbc.dao.BoardDAO;

import com.jdbc.dto.BoardDTO;
import com.jdbc.util.MyUtil;

@Controller
public class BoardController {

	@Autowired
	@Qualifier("boardDAO")
	BoardDAO dao;

	@Autowired
	MyUtil myUtil;

	@RequestMapping(value="/", method = RequestMethod.GET)
	public String home() {

		return "index";

	}

	/*@RequestMapping(value="/created.action",
			method = {RequestMethod.GET})
	public String created() {

		return "bbs/created";

	}*/

	@RequestMapping(value="/created.action")
	public ModelAndView created() {


		ModelAndView mav = new ModelAndView();
		mav.setViewName("bbs/created");

		return mav;

	}

	@RequestMapping(value="/created_ok.action",
			method = RequestMethod.POST)
	public String created_ok(BoardDTO dto,
			HttpServletRequest req) {


		int maxNum = dao.getMaxNum();

		dto.setNum(maxNum + 1);
		dto.setIpAddr(req.getRemoteAddr());
		dao.insertData(dto);

		return "redirect:/list.action";
	}

	@RequestMapping(value = "list.action", method = {RequestMethod.GET,RequestMethod.POST})
	public String list(HttpServletRequest req) throws Exception {

		String cp = req.getContextPath();

		String pageNum = req.getParameter("pageNum");
		int currentPage = 1;
		if(pageNum != null) {
			currentPage = Integer.parseInt(pageNum);
		}

		// 검색 처리
		String searchKey = req.getParameter("searchKey");
		String searchValue = req.getParameter("searchValue");

		if(searchValue == null) {
			searchKey = "subject";
			searchValue = "";
		}else {
			if(req.getMethod().equalsIgnoreCase("GET")) {
				searchValue = URLDecoder.decode(searchValue, "UTF-8");
			}
		}

		// 전체 게시글 수
		int dataCount = dao.getDataCount(searchKey, searchValue);

		// 페이지 계산
		int numPerPage = 5;
		int totalPage = myUtil.getPageCount(numPerPage, dataCount);
		if(currentPage > totalPage) {
			currentPage = totalPage;
		}

		// DB에서 가져올 시작, 끝 위치
		int start = (currentPage-1) * numPerPage + 1;
		int end = currentPage * numPerPage;

		// 게시글 목록 가져오기
		List<BoardDTO> lists = dao.getLists(start, end, searchKey, searchValue);

		// 검색 파라미터 처리
		String param = "";
		if(searchValue != null && !searchValue.equals("")) {
			param = "searchKey=" + searchKey;
			param += "&searchValue=" + URLEncoder.encode(searchValue, "UTF-8");
		}

		// 목록, 페이지 이동 링크
		String listUrl = cp + "list.action";
		if(!param.equals("")) {
			listUrl += "?" + param;
		}
		String pageIndexList = myUtil.pageIndexList(currentPage, totalPage, listUrl);

		// 글보기 URL
		String articleUrl = cp + "/article.action?pageNum=" + currentPage;
		if(!param.equals("")) {
			articleUrl += "&" + param;
		}

		// JSP에 전달할 데이터 저장
		req.setAttribute("lists", lists);
		req.setAttribute("pageIndexList", pageIndexList);
		req.setAttribute("dataCount", dataCount);
		req.setAttribute("articleUrl", articleUrl);

		return "bbs/list";

	}

	@RequestMapping(value = "/article.action", method = {RequestMethod.GET,RequestMethod.POST})
	public ModelAndView article(HttpServletRequest req, HttpServletResponse resp) 
			throws Exception {

		String cp = req.getContextPath();

		int num = Integer.parseInt(req.getParameter("num"));
		String pageNum = req.getParameter("pageNum");

		// 검색 파라미터 처리
		String searchKey = req.getParameter("searchKey");
		String searchValue = req.getParameter("searchValue");

		if(searchValue != null) {				
			if(req.getMethod().equalsIgnoreCase("GET")){
				searchValue = URLDecoder.decode(searchValue,"UTF-8");
			}				
		}else {
			searchKey = "subject";
			searchValue = "";
		}

		// 조회수 증가
		dao.updateHitCount(num);

		// 글 데이터 가져오기
		BoardDTO dto = dao.getReadData(num);

		if(dto == null) { // 없는 글이면 목록으로 이동
			
			// return redirect:/list.action;

			ModelAndView mav = new ModelAndView();
			
			mav.setViewName("redirect:/list.action");
			
			return mav;

		}

		// 줄 수 구하기
		int lineSu = dto.getContent().split("\n").length;

		// 개행 문자를 <br/>로 변경
		dto.setContent(dto.getContent().replaceAll("\n", "<br/>"));

		// 파라미터 조합
		String param = "pageNum=" + pageNum;
		if(searchValue!=null && !searchValue.equals("")) {
			param += "&searchKey=" + searchKey;
			param += "&searchValue=" + URLEncoder.encode(searchValue, "UTF-8");
		}

		/*
		// JSP에 전달
		req.setAttribute("dto", dto);
		req.setAttribute("params", param);
		req.setAttribute("lineSu", lineSu);
		req.setAttribute("pageNum", pageNum);			

		
		url = "/sboard/article.jsp";			
		forward(req, resp, url);
		*/
		
		ModelAndView mav = new ModelAndView();
		
		mav.addObject("dto", dto);
		mav.addObject("params", param);
		mav.addObject("lineSu", lineSu);
		mav.addObject("pageNum", pageNum);	
		
		mav.setViewName("bbs/article");
		
		return mav;


	}
	
	@RequestMapping(value="/updated.action",
			method = {RequestMethod.GET,RequestMethod.POST})
	public String updated(HttpServletRequest req,
			HttpServletResponse resp)throws Exception {
		
		String cp = req.getContextPath();
		
		int num = Integer.parseInt(req.getParameter("num"));
		String pageNum = req.getParameter("pageNum");
		
		String searchKey = req.getParameter("searchKey");
		String searchValue = req.getParameter("searchValue");
		
		if(searchValue != null) {
			if(req.getMethod().equalsIgnoreCase("GET")){
				searchValue = URLDecoder.decode(searchValue, "UTF-8");
			}				
		}else {
			searchKey = "subject";
			searchValue = "";
		}
		
		// 글 데이터 가져오기
		BoardDTO dto = dao.getReadData(num);
		
		if(dto == null) {
			return "redirect:/list.action";
		}
		
		// 파라미터 처리
		String param = "pageNum=" + pageNum;
		if(searchValue != null && !searchValue.equals("")) {
			param += "&searchKey=" + searchKey;
			param += "&searchValue=" + URLDecoder.decode(searchValue, "UTF-8");
		}
		
		// JSP에 전달
		req.setAttribute("dto", dto);
		req.setAttribute("pageNum", pageNum);
		req.setAttribute("params", param);
		req.setAttribute("searchKey", searchKey);
		req.setAttribute("searchValue", searchValue);
		
		return "bbs/updated";
	
	}
	
	@RequestMapping(value="/updated_ok.action",
			method = {RequestMethod.GET,RequestMethod.POST})
	public String updated_ok(BoardDTO dto,HttpServletRequest req,
			HttpServletResponse resp)throws Exception {
		
		String pageNum = req.getParameter("pageNum");
		String searchKey = req.getParameter("searchKey");
		String searchValue = req.getParameter("searchValue");
		
		dao.updateData(dto);
		
		// 파라미터 재조합 후 목록으로 이동
		String param = "pageNum=" + pageNum;
		if(searchValue != null && !searchValue.equals("")) {
			param += "&searchKey=" + searchKey;
			param += "&searchValue=" + URLDecoder.decode(searchValue, "UTF-8");
		}
		
		return "redirect:/list.action?" + param;
		
	
	}
	
	@RequestMapping(value="/deleted_ok.action",
			method = {RequestMethod.GET,RequestMethod.POST})
	public String deleted_ok(BoardDTO dto,HttpServletRequest req,
			HttpServletResponse resp)throws Exception {
	
	int num = Integer.parseInt(req.getParameter("num"));
	String pageNum = req.getParameter("pageNum");
	
	String searchKey = req.getParameter("searchKey");
	String searchValue = req.getParameter("searchValue");
	
	// DB에서 글 삭제
	dao.deleteData(num);
	
	// 파라미터 재조합 후 목록으로 이동
	String param = "pageNum=" + pageNum;
	if(searchValue != null && !searchValue.equals("")) {
		param += "&searchKey=" + searchKey;
		param += "&searchValue=" + URLDecoder.decode(searchValue, "UTF-8");
	}
	
	return "redirect:/list.action?" + param;

	}
}
