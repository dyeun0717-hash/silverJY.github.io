package com.jdbc.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;

import com.jdbc.dto.BoardDTO;

public class BoardDAO {
	
	private SqlSessionTemplate sessionTemplate; // 커넥션 풀(DataSource)
	
	public void setSessionTemplate(SqlSessionTemplate sessionTemplate) {
		this.sessionTemplate = sessionTemplate;
		
	}
	
	// 게시글 번호 최대값 가져오기
	public int getMaxNum() {
		
		int maxNum = 0;
		
		maxNum = sessionTemplate.selectOne("com.board.maxNum");
		
		return maxNum;
	}
	
	// 게시글 추가
	public void insertData(BoardDTO dto) {
		
		sessionTemplate.insert("com.board.insertData",dto);
				
	}
	
	// 전체 게시글 수
	public int getDataCount(String searchKey,String searchValue) {
		
		Map<String,Object> params = new HashMap<String, Object>();
		
		params.put("searchKey",searchKey);
		params.put("searchValue",searchValue);
		
		int totalCount = 
				sessionTemplate.selectOne("com.board.getDataCount",params);
		
		return totalCount;
	}	
	
	// 게시글 목록(페이징 처리)
	public List<BoardDTO> getLists(int start,int end,
			String searchKey,String searchValue){
		
		Map<String,Object> params = new HashMap<String, Object>();
		
		params.put("start",start);
		params.put("end",end);
		params.put("searchKey",searchKey);
		params.put("searchValue",searchValue);
		
		List<BoardDTO> lists = 
				sessionTemplate.selectList("com.board.getLists",params);

		return lists;
	}
	
	// 조회수 증가
	public void updateHitCount(int num) {
		
		sessionTemplate.update("com.board.updateHitCount",num);
	
	}
	
	// 특정 게시글 읽기
	public BoardDTO getReadData(int num) {
		

		BoardDTO dto = 
				sessionTemplate.selectOne("com.board.getReadData",num);
			
		return dto;
	}
	
	// 게시글 수정
	public void updateData(BoardDTO dto) {
		sessionTemplate.update("com.board.updateData",dto);	
	}	

	// 게시글 삭제
	public void deleteData(int num) {
	
		sessionTemplate.delete("com.board.deleteData",num);
	}
}
