#!/usr/bin/env python3
"""
向量库初始化脚本
用于将知识库文档导入向量库
"""

import os
import sys
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.utils.vector_store import create_vector_store, get_embeddings
from app.services.qa_service import QAService


def init_vector_db():
    """
    初始化向量库
    """
    knowledge_base_path = os.path.join(
        os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
        "app", "data", "knowledge_base"
    )
    
    print(f"知识库路径: {knowledge_base_path}")
    
    if not os.path.exists(knowledge_base_path):
        print(f"错误：知识库路径不存在: {knowledge_base_path}")
        return False
    
    files = os.listdir(knowledge_base_path)
    txt_files = [f for f in files if f.endswith('.txt')]
    
    if not txt_files:
        print("警告：知识库中没有找到txt文件")
        return False
    
    print(f"找到 {len(txt_files)} 个文档文件:")
    for f in txt_files:
        print(f"  - {f}")
    
    try:
        print("\n正在创建向量库...")
        vector_store = create_vector_store(knowledge_base_path)
        print("向量库创建成功！")
        
        print("\n正在初始化QA服务...")
        qa_service = QAService()
        stats = qa_service.get_vector_store_stats()
        print(f"向量库状态: {stats['status']}")
        print(f"文档数量: {stats['document_count']}")
        
        return True
        
    except Exception as e:
        print(f"初始化失败: {e}")
        return False


def update_vector_db():
    """
    更新向量库（添加新文档）
    """
    print("\n更新向量库...")
    try:
        qa_service = QAService()
        stats_before = qa_service.get_vector_store_stats()
        print(f"更新前文档数量: {stats_before['document_count']}")
        
        knowledge_base_path = os.path.join(
            os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
            "app", "data", "knowledge_base"
        )
        
        vector_store = create_vector_store(knowledge_base_path)
        print("向量库已更新")
        
        stats_after = qa_service.get_vector_store_stats()
        print(f"更新后文档数量: {stats_after['document_count']}")
        
        return True
        
    except Exception as e:
        print(f"更新失败: {e}")
        return False


if __name__ == "__main__":
    print("=" * 50)
    print("非遗知识库向量库初始化工具")
    print("=" * 50)
    
    if len(sys.argv) > 1 and sys.argv[1] == "update":
        success = update_vector_db()
    else:
        success = init_vector_db()
    
    if success:
        print("\n✅ 操作成功完成！")
        print("\n接下来请：")
        print("1. 确保已在 .env 文件中配置好 API Key")
        print("2. 启动 FastAPI 服务: uvicorn main:app --reload")
        print("3. 访问 http://localhost:8000/docs 查看API文档")
    else:
        print("\n❌ 操作失败")
        sys.exit(1)