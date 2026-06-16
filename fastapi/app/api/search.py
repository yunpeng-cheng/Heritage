from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from app.services.search_service import SearchService

router = APIRouter()
search_service = SearchService()


class SearchRequest(BaseModel):
    """
    搜索请求模型
    """
    query: str
    k: int = 3


class SearchResponse(BaseModel):
    """
    搜索响应模型
    """
    results: list


@router.post("/search", response_model=SearchResponse)
async def search(request: SearchRequest):
    """
    搜索相关文档
    :param request: 搜索请求
    :return: 搜索结果列表
    """
    try:
        results = search_service.search(request.query, request.k)
        return SearchResponse(results=results)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/search/with-score", response_model=SearchResponse)
async def search_with_score(request: SearchRequest):
    """
    搜索相关文档并返回相似度分数
    :param request: 搜索请求
    :return: 带分数的搜索结果列表
    """
    try:
        results = search_service.search_with_score(request.query, request.k)
        return SearchResponse(results=results)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
