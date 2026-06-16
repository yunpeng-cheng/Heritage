from fastapi import APIRouter, HTTPException
from fastapi.responses import StreamingResponse
from pydantic import BaseModel
from app.services.qa_service import QAService

router = APIRouter()
qa_service = QAService()


class QARequest(BaseModel):
    """
    问答请求模型
    """
    question: str
    chat_history: list = []


class QAResponse(BaseModel):
    """
    问答响应模型
    """
    answer: str
    sources: list
    success: bool
    error: str | None


class QASummary(BaseModel):
    """
    QA服务状态摘要
    """
    status: str
    document_count: int


@router.post("/qa", response_model=QAResponse)
async def get_answer(request: QARequest):
    """
    获取问答答案
    :param request: 问答请求
    :return: 问答响应
    """
    try:
        result = qa_service.answer_question(request.question, request.chat_history)
        return QAResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/qa/stream")
async def get_stream_answer(request: QARequest):
    """
    流式获取问答答案
    :param request: 问答请求
    :return: 流式响应
    """
    try:
        async def generate():
            for chunk in qa_service.stream_answer(request.question, request.chat_history):
                yield f"data: {chunk}\n\n"
        
        return StreamingResponse(generate(), media_type="text/event-stream")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/qa/status", response_model=QASummary)
async def get_qa_status():
    """
    获取QA服务状态
    :return: 服务状态摘要
    """
    try:
        stats = qa_service.get_vector_store_stats()
        return QASummary(
            status=stats["status"],
            document_count=stats["document_count"]
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/qa/health")
async def health_check():
    """
    健康检查接口
    :return: 健康状态
    """
    return {"status": "healthy", "service": "QA"}