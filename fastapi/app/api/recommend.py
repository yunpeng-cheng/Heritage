from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from app.services.recommend_service import RecommendService

router = APIRouter()
recommend_service = RecommendService()


class RecommendRequest(BaseModel):
    """
    推荐请求模型
    """
    user_interest: str
    count: int = 3


class RecommendResponse(BaseModel):
    """
    推荐响应模型
    """
    recommendations: list


@router.post("/recommend/exhibits", response_model=RecommendResponse)
async def recommend_exhibits(request: RecommendRequest):
    """
    推荐展品
    :param request: 推荐请求
    :return: 推荐的展品列表
    """
    try:
        recommendations = recommend_service.recommend_exhibits(
            request.user_interest,
            request.count
        )
        return RecommendResponse(recommendations=recommendations)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/recommend/activities", response_model=RecommendResponse)
async def recommend_activities(request: RecommendRequest):
    """
    推荐活动
    :param request: 推荐请求
    :return: 推荐的活动列表
    """
    try:
        recommendations = recommend_service.recommend_activities(
            request.user_interest,
            request.count
        )
        return RecommendResponse(recommendations=recommendations)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
