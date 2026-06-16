from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from app.services.generate_service import GenerateService

router = APIRouter()
generate_service = GenerateService()


class ExhibitRequest(BaseModel):
    """
    展品介绍请求模型（基础版）
    """
    name: str
    category: str
    origin: str
    history: str
    craftsmanship: str


class ActivityRequest(BaseModel):
    """
    活动文案请求模型（基础版）
    """
    name: str
    time: str
    location: str
    content: str
    features: str


class NewsRequest(BaseModel):
    """
    资讯文章请求模型（基础版）
    """
    title: str
    keywords: str
    content: str
    background: str


class ExhibitEnhancedRequest(BaseModel):
    """
    展品介绍请求模型（增强版）
    """
    name: str
    category: str
    level: str = "国家级"
    region: str
    history: str
    craftsmanship: str
    cultural_significance: str
    inheritance_status: str


class ActivityEnhancedRequest(BaseModel):
    """
    活动文案请求模型（增强版）
    """
    name: str
    theme: str
    time: str
    location: str
    content: str
    highlights: str
    participation: str


class NewsEnhancedRequest(BaseModel):
    """
    资讯文章请求模型（增强版）
    """
    topic: str
    keywords: str
    angle: str
    background: str


class GenerateResponse(BaseModel):
    """
    生成响应模型
    """
    success: bool = True
    content: str
    word_count: int = 0
    message: str = "生成成功"


@router.post("/generate/exhibit", response_model=GenerateResponse)
async def generate_exhibit(request: ExhibitRequest):
    """
    生成展品介绍（基础版）
    :param request: 展品信息
    :return: 生成的介绍文本
    """
    try:
        content = generate_service.generate_exhibit_intro(
            request.name,
            request.category,
            request.origin,
            request.history,
            request.craftsmanship
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="展品介绍生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/generate/activity", response_model=GenerateResponse)
async def generate_activity(request: ActivityRequest):
    """
    生成活动文案（基础版）
    :param request: 活动信息
    :return: 生成的文案文本
    """
    try:
        content = generate_service.generate_activity_copy(
            request.name,
            request.time,
            request.location,
            request.content,
            request.features
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="活动文案生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/generate/news", response_model=GenerateResponse)
async def generate_news(request: NewsRequest):
    """
    生成资讯文章（基础版）
    :param request: 资讯信息
    :return: 生成的资讯文章
    """
    try:
        content = generate_service.generate_news_article(
            request.title,
            request.keywords,
            request.content,
            request.background
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="资讯文章生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/generate/exhibit/enhanced", response_model=GenerateResponse)
async def generate_exhibit_enhanced(request: ExhibitEnhancedRequest):
    """
    生成展品介绍（增强版）
    :param request: 展品详细信息
    :return: 生成的介绍文本
    """
    try:
        content = generate_service.generate_exhibit_intro_enhanced(
            request.name,
            request.category,
            request.level,
            request.region,
            request.history,
            request.craftsmanship,
            request.cultural_significance,
            request.inheritance_status
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="展品介绍（增强版）生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/generate/activity/enhanced", response_model=GenerateResponse)
async def generate_activity_enhanced(request: ActivityEnhancedRequest):
    """
    生成活动文案（增强版）
    :param request: 活动详细信息
    :return: 生成的文案文本
    """
    try:
        content = generate_service.generate_activity_copy_enhanced(
            request.name,
            request.theme,
            request.time,
            request.location,
            request.content,
            request.highlights,
            request.participation
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="活动文案（增强版）生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/generate/news/enhanced", response_model=GenerateResponse)
async def generate_news_enhanced(request: NewsEnhancedRequest):
    """
    生成资讯文章（增强版）
    :param request: 资讯详细信息
    :return: 生成的资讯文章
    """
    try:
        content = generate_service.generate_news_article_enhanced(
            request.topic,
            request.keywords,
            request.angle,
            request.background
        )
        return GenerateResponse(
            content=content,
            word_count=len(content),
            message="资讯文章（增强版）生成成功"
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
