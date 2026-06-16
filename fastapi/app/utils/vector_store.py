import os
import logging
from dotenv import load_dotenv
from langchain_openai import OpenAIEmbeddings
from langchain_community.vectorstores import FAISS
from langchain_community.document_loaders import TextLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter

load_dotenv()

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def get_embeddings():
    """
    获取嵌入模型
    :return: 嵌入模型实例
    """
    dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
    
    if dashscope_api_key and dashscope_api_key != "your_dashscope_api_key_here":
        try:
            from langchain_community.embeddings import DashScopeEmbeddings
            logger.info("使用阿里云百炼嵌入模型")
            return DashScopeEmbeddings(
                model="text-embedding-v1", 
                dashscope_api_key=dashscope_api_key
            )
        except ImportError as e:
            logger.warning(f"DashScopeEmbeddings 导入失败: {e}")
        except Exception as e:
            logger.warning(f"DashScopeEmbeddings 初始化失败: {e}")
    
    logger.info("使用 OpenAI 嵌入模型")
    return OpenAIEmbeddings()


def create_vector_store(data_dir):
    """
    创建向量存储
    :param data_dir: 数据目录
    :return: 向量存储实例
    """
    logger.info(f"开始创建向量库，数据目录: {data_dir}")
    
    documents = []
    for file in os.listdir(data_dir):
        if file.endswith('.txt'):
            file_path = os.path.join(data_dir, file)
            try:
                loader = TextLoader(file_path, encoding='utf-8')
                docs = loader.load()
                documents.extend(docs)
                logger.info(f"加载文档: {file}")
            except Exception as e:
                logger.error(f"加载文档失败 {file}: {e}")
    
    if not documents:
        logger.error("没有找到任何文档")
        raise ValueError("知识库中没有找到txt文档")
    
    logger.info(f"共加载 {len(documents)} 个文档")
    
    text_splitter = RecursiveCharacterTextSplitter(chunk_size=300, chunk_overlap=50)
    split_docs = text_splitter.split_documents(documents)
    logger.info(f"文档分块完成，共 {len(split_docs)} 个块")
    
    embeddings = get_embeddings()
    logger.info("开始生成向量嵌入...")
    
    vector_store = FAISS.from_documents(split_docs, embeddings)
    logger.info("向量库创建完成")
    
    vector_store.save_local("vector_db")
    logger.info("向量库已保存到本地")
    
    return vector_store


def load_vector_store():
    """
    加载向量存储
    :return: 向量存储实例
    """
    embeddings = get_embeddings()
    vector_store = FAISS.load_local("vector_db", embeddings, allow_dangerous_deserialization=True)
    return vector_store