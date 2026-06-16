import os
import logging
from dotenv import load_dotenv
from langchain_openai import ChatOpenAI
from langchain_community.vectorstores import FAISS
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser
from langchain_core.documents import Document

from app.utils.vector_store import load_vector_store, get_embeddings
from app.utils.prompt_templates import QA_PROMPT, QA_PROMPT_WITH_HISTORY

load_dotenv()

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def get_llm(temperature=0.3):
    """
    获取语言模型
    :param temperature: 温度参数，控制输出随机性
    :return: 语言模型实例
    """
    dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
    
    if dashscope_api_key and dashscope_api_key != "your_dashscope_api_key_here":
        try:
            from app.utils.dashscope_llm import get_dashscope_llm
            llm = get_dashscope_llm(temperature=temperature)
            if llm:
                logger.info("使用阿里云百炼模型 (自定义包装器)")
                return llm
        except ImportError as e:
            logger.warning(f"DashScope 包装器导入失败: {e}")
        except Exception as e:
            logger.warning(f"DashScope LLM 初始化失败: {e}")
    
    logger.info("使用OpenAI模型")
    return ChatOpenAI(temperature=temperature)


class QAService:
    def __init__(self):
        """
        初始化问答服务
        """
        self.vector_store = None
        self.llm = None
        
        self._init_vector_store()
        self._init_llm()
    
    def _init_vector_store(self):
        """
        初始化向量库
        """
        try:
            self.vector_store = load_vector_store()
            logger.info("向量库加载成功")
        except Exception as e:
            logger.warning(f"向量库加载失败，创建空向量库: {e}")
            embeddings = get_embeddings()
            empty_doc = Document(page_content="")
            self.vector_store = FAISS.from_documents([empty_doc], embeddings)
    
    def _init_llm(self):
        """
        初始化语言模型
        """
        try:
            self.llm = get_llm(temperature=0.3)
            logger.info("语言模型初始化成功")
        except Exception as e:
            logger.error(f"语言模型初始化失败: {e}")
            raise
    
    def _format_sources(self, docs):
        """
        格式化来源信息
        :param docs: 文档列表
        :return: 格式化后的来源列表
        """
        sources = []
        for i, doc in enumerate(docs, 1):
            source_info = {
                "id": i,
                "content": doc.page_content[:200] if doc.page_content else "",
                "metadata": doc.metadata if doc.metadata else {}
            }
            sources.append(source_info)
        return sources
    
    def _build_chat_history(self, chat_history):
        """
        构建对话历史字符串
        :param chat_history: 对话历史列表，格式为 [(question, answer), ...]
        :return: 格式化的对话历史字符串
        """
        if not chat_history:
            return ""
        
        history_str = ""
        for i, (question, answer) in enumerate(chat_history[-5:], 1):
            history_str += f"对话{i}：\n用户：{question}\n专家：{answer}\n\n"
        return history_str
    
    def _retrieve_context(self, question):
        """
        从向量库检索相关上下文
        :param question: 用户问题
        :return: 上下文字符串
        """
        if not self.vector_store:
            return ""
        
        try:
            docs = self.vector_store.similarity_search(question, k=3)
            context = "\n\n".join([doc.page_content for doc in docs])
            return context
        except Exception as e:
            logger.error(f"检索上下文失败: {e}")
            return ""
    
    def answer_question(self, question, chat_history=None):
        """
        回答用户问题
        :param question: 用户问题
        :param chat_history: 聊天历史列表，格式为 [(question, answer), ...]
        :return: 包含回答和来源的字典
        """
        if not self.llm:
            return {
                "answer": "问答服务暂未就绪，请稍后重试",
                "sources": [],
                "success": False,
                "error": "语言模型未初始化"
            }
        
        try:
            logger.info(f"处理用户问题: {question[:50]}...")
            
            context = self._retrieve_context(question)
            
            if chat_history and len(chat_history) > 0:
                history_str = self._build_chat_history(chat_history)
                prompt_text = QA_PROMPT_WITH_HISTORY.format(
                    chat_history=history_str,
                    context=context,
                    question=question
                )
            else:
                prompt_text = QA_PROMPT.format(
                    context=context,
                    question=question
                )
            
            answer = self.llm.predict(prompt_text)
            
            docs = self.vector_store.similarity_search(question, k=3) if self.vector_store else []
            sources = self._format_sources(docs)
            
            return {
                "answer": answer,
                "sources": sources,
                "success": True,
                "error": None
            }
        
        except Exception as e:
            logger.error(f"回答问题失败: {e}")
            return {
                "answer": f"回答问题时出现错误: {str(e)}",
                "sources": [],
                "success": False,
                "error": str(e)
            }
    
    def update_vector_store(self, documents):
        """
        更新向量库
        :param documents: 文档列表
        :return: 更新是否成功
        """
        try:
            if documents:
                self.vector_store.add_documents(documents)
                self.vector_store.save_local("vector_db")
                logger.info(f"向量库已更新，添加了 {len(documents)} 个文档")
                return True
            return False
        except Exception as e:
            logger.error(f"更新向量库失败: {e}")
            return False
    
    def get_vector_store_stats(self):
        """
        获取向量库统计信息
        :return: 统计信息字典
        """
        if not self.vector_store:
            return {"document_count": 0, "status": "unavailable"}
        
        try:
            doc_count = len(self.vector_store.index_to_docstore_id)
            return {
                "document_count": doc_count,
                "status": "available"
            }
        except Exception as e:
            logger.error(f"获取向量库统计失败: {e}")
            return {"document_count": 0, "status": "error"}