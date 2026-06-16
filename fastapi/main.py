#导入跨域
from fastapi.middleware.cors import CORSMiddleware
# 导入FastAPI
from fastapi import FastAPI
#导入BaseModel
from pydantic import BaseModel
# 导入API路由
from app.api import qa, generate, recommend, search

# 创建应用实例
app = FastAPI(title="AI赋能模块", version="1.0")
# 配置跨域
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 允许所有来源（生产可改具体域名）
    allow_credentials=True,
    allow_methods=["*"],  # 允许所有请求方式
    allow_headers=["*"],  # 允许所有请求头
)

# 注册API路由
app.include_router(qa.router, prefix="/api/ai", tags=["智能问答"])
app.include_router(generate.router, prefix="/api/ai", tags=["内容生成"])
app.include_router(recommend.router, prefix="/api/ai", tags=["推荐服务"])
app.include_router(search.router, prefix="/api/ai", tags=["智能检索"])

# 定义请求体格式
class Item(BaseModel):
    name: str
    price: float
    desc: str | None = None  # 可选参数

# 根路径接口
@app.get("/")
def home():
    return {"message": "欢迎使用AI赋能模块！"}

# 1. 路径参数
@app.get("/user/{user_id}")
def get_user(user_id: int):  # 自动校验类型必须是数字
    return {"user_id": user_id, "name": "测试用户"}

# 2. 查询参数
@app.get("/search")
def search(keyword: str, page: int = 1):  # page默认值=1
    return {"keyword": keyword, "page": page}

# POST接口：接收JSON数据
@app.post("/item")
def create_item(item: Item):
    return {
        "msg": "创建成功",
        "data": item.dict()
    }