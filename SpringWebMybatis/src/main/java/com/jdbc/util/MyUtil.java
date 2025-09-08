package com.jdbc.util;

public class MyUtil {  // 페이징 처리 기능을 모아놓은 유틸리티 클래스입니다.
	
	/**
	 * 전체 페이지 개수를 계산하는 메서드입니다.
	 * 
	 * @param numPerPage 한 페이지당 보여줄 데이터(게시글) 개수
	 * @param dataCount 전체 데이터(게시글) 개수
	 * @return 필요한 총 페이지 수
	 */
	
	public int getPageCount(int numPerPage, int dataCount) {
		
		// 전체 페이지 수를 저장할 변수 초기화
		int pageCount = 0;
		
		// 총 데이터 수를 페이지당 데이터 수로 나눈 몫을 계산
		pageCount = dataCount / numPerPage;
		
		// 나머지가 존재하면, 즉 마지막 페이지에 남은 데이터가 있으면 페이지 수를 1 증가
		// 예: 52개 데이터, 페이지당 10개 → 5페이지 + 나머지 2개 → 총 6페이지 필요
		if(dataCount % numPerPage != 0) {
			pageCount++;
		}
		
		// 계산된 총 페이지 수 반환
		return pageCount;
	}
	
	// 페이징 처리 메소드 
	public String pageIndexList(int currentPage, int totalPage, String listUrl) {
	    
	    int numPerBlock = 5;  // 한 블록에 보여줄 페이지 번호 개수(예:◀이전 6 7 8 9 10 다음▶)
	    
	    int currentPageSetup; // 현재 블록 시작 페이지 바로 전 페이지 번호(◀이전 버튼이 누르는 값)
	    
	    int page;             // 페이지 번호 반복용 변수, 반복문에서 사용
	    
	    StringBuffer sb = new StringBuffer();  // 페이지 링크들을 모아놓을 객체
	    
	    // 현재 페이지나 전체 페이지가 0이면 보여줄 페이지가 없으므로 빈 문자열 반환
	    if(currentPage == 0 || totalPage == 0) {
	        return "";
	    }
	    

		//list.jsp 
	    //list.jsp?searchKey=name&searchValue=suzi
	  
	 // listUrl에 이미 '?' 문자가 포함되어 있는지 검사
	 // URL에 이미 파라미터가 있으면 '&', 없으면 '?' 붙이기
	    if(listUrl.indexOf("?") != -1) {
	        listUrl += "&";  // 기존 파라미터 뒤에 추가 연결용 앰퍼샌드(&) 붙임
	    } else {
	        listUrl += "?";  // 파라미터가 없으면 물음표(?) 붙여서 쿼리 시작
	    }

	    // 현재 페이지가 속한 블록 시작 페이지 계산
	    /* 현재 페이지가 몇 번째 블록에 속하는지 계산
           한 블록은 numPerBlock(5) 페이지를 가짐
           예: currentPage=7, numPerBlock=5 → (7/5)*5=5, 즉 6~10 페이지 블록이 시작될 위치는 5*/
	    
	    currentPageSetup = (currentPage / numPerBlock) * numPerBlock;

	    // 현재 페이지가 블록 끝이면 블록 시작 위치 한 칸 뒤로 이동
	    /* currentPage가 블록의 끝 번호일 때(예: 5, 10, 15 등) -
	    이 경우 currentPageSetup에서 한 블록 뒤로 밀어내야 하므로 다시 numPerBlock을 뺌
	    예: currentPage=10, (10/5)*5=10 → 실제 블록 시작은 5여야 하므로 5를 뺌*/
	    if(currentPage % numPerBlock == 0) {
	        currentPageSetup -= numPerBlock;
	    }
	    
	 // ◀이전 블록 링크
	    if(totalPage > numPerBlock && currentPageSetup > 0) {
	        sb.append("<a href=\"" + listUrl + "pageNum=" +
	                  currentPageSetup + "\">◀이전</a>&nbsp;");
	    }

	    // 페이지 번호 출력
	    // 페이지 번호 출력 반복문
	    // 조건: 
	    // 1) page <= totalPage → 전체 페이지보다 크면 안 됨
	    // 2) page <= currentPageSetup + numPerBlock → 블록 끝 번호까지만 출력
	    page = currentPageSetup + 1;
	    while (page <= totalPage && page <= (currentPageSetup + numPerBlock)) {
	        if(page == currentPage) // 현재 페이지 강조
	            sb.append("<font color=\"Fuchsia\">" + page + "</font>&nbsp;");
	        else // 나머지는 링크  // 예: <a href="list.jsp?pageNum=7">7</a>&nbsp;
	            sb.append("<a href=\"" + listUrl + "pageNum=" + page + "\">" + page +"</a>&nbsp;");
	        page++;
	    }

	    // 다음 블록 링크 만들기
	    // 조건: 남은 페이지가 한 블록보다 많으면 다음 블록 존재
	    // totalPage - currentPageSetup > numPerBloc
	    
	    // 다음▶ 블록 링크
	    // 예: <a href="list.jsp?pageNum=11">다음▶</a>&nbsp;
	    if (totalPage - currentPageSetup > numPerBlock) {
	        sb.append("<a href=\"" + listUrl + "pageNum=" + page + "\">다음▶</a>&nbsp;");
	    }

	    // 완성된 페이지 HTML 반환
	    return sb.toString();
	
	}
}


