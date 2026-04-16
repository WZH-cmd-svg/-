/**
 * 图片上传组件
 * 支持多图上传、预览、拖拽排序、删除功能
 */
class ImageUploader {
    constructor(containerId, options = {}) {
        this.container = document.getElementById(containerId);
        this.options = {
            maxFiles: options.maxFiles || 5,
            maxSize: options.maxSize || 5, // MB
            accept: options.accept || 'image/*',
            uploadUrl: options.uploadUrl || '/item/upload',
            onUploadComplete: options.onUploadComplete || (() => {}),
            onFilesChange: options.onFilesChange || (() => {})
        };
        
        this.files = []; // 已上传的文件列表
        this.uploading = false;
        
        this.init();
    }
    
    init() {
        this.render();
        this.bindEvents();
    }
    
    /**
     * 渲染组件
     */
    render() {
        this.container.innerHTML = `
            <div class="image-uploader">
                <div class="upload-area" id="uploadArea">
                    <div class="upload-icon">
                        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
                            <polyline points="17 8 12 3 7 8"></polyline>
                            <line x1="12" y1="3" x2="12" y2="15"></line>
                        </svg>
                    </div>
                    <div class="upload-text">
                        <p class="main-text">点击或拖拽上传图片</p>
                        <p class="sub-text">支持 JPG、PNG、GIF 格式，单张不超过 ${this.options.maxSize}MB，最多${this.options.maxFiles}张</p>
                    </div>
                    <input type="file" id="fileInput" multiple accept="${this.options.accept}" style="display:none;">
                </div>
                
                <div class="preview-list" id="previewList"></div>
                
                <div class="upload-progress" id="uploadProgress" style="display:none;">
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: 0%"></div>
                    </div>
                    <span class="progress-text">上传中...</span>
                </div>
            </div>
            
            <style>
                .image-uploader {
                    width: 100%;
                }
                
                .upload-area {
                    border: 3px dashed #d9d9d9;
                    border-radius: 15px;
                    padding: 50px 30px;
                    text-align: center;
                    cursor: pointer;
                    transition: all 0.3s ease;
                    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
                    position: relative;
                    overflow: hidden;
                }
                
                .upload-area::before {
                    content: '';
                    position: absolute;
                    top: -50%;
                    left: -50%;
                    width: 200%;
                    height: 200%;
                    background: radial-gradient(circle, rgba(102,126,234,0.1) 0%, transparent 70%);
                    animation: pulse 3s ease-in-out infinite;
                }
                
                @keyframes pulse {
                    0%, 100% { transform: scale(1); opacity: 0.5; }
                    50% { transform: scale(1.1); opacity: 0.8; }
                }
                
                .upload-area:hover,
                .upload-area.drag-over {
                    border-color: #667eea;
                    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                    transform: translateY(-2px);
                    box-shadow: 0 10px 40px rgba(102,126,234,0.3);
                }
                
                .upload-area:hover .upload-icon svg,
                .upload-area.drag-over .upload-icon svg {
                    stroke: #fff;
                    transform: scale(1.1);
                }
                
                .upload-area:hover .upload-text .main-text,
                .upload-area:hover .upload-text .sub-text,
                .upload-area.drag-over .upload-text .main-text,
                .upload-area.drag-over .upload-text .sub-text {
                    color: #fff;
                }
                
                .upload-icon {
                    margin-bottom: 20px;
                    display: inline-block;
                    transition: all 0.3s ease;
                }
                
                .upload-icon svg {
                    stroke: #667eea;
                    transition: all 0.3s ease;
                }
                
                .upload-text .main-text {
                    font-size: 1.2rem;
                    font-weight: 600;
                    color: #333;
                    margin-bottom: 10px;
                    transition: all 0.3s ease;
                }
                
                .upload-text .sub-text {
                    font-size: 0.9rem;
                    color: #999;
                    transition: all 0.3s ease;
                }
                
                .preview-list {
                    display: grid;
                    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
                    gap: 15px;
                    margin-top: 20px;
                }
                
                .preview-item {
                    position: relative;
                    aspect-ratio: 1;
                    border-radius: 12px;
                    overflow: hidden;
                    box-shadow: 0 4px 15px rgba(0,0,0,0.1);
                    transition: all 0.3s ease;
                    cursor: move;
                    background: #fff;
                }
                
                .preview-item:hover {
                    transform: translateY(-5px);
                    box-shadow: 0 8px 25px rgba(102,126,234,0.3);
                }
                
                .preview-item img {
                    width: 100%;
                    height: 100%;
                    object-fit: cover;
                }
                
                .preview-item .overlay {
                    position: absolute;
                    top: 0;
                    left: 0;
                    right: 0;
                    bottom: 0;
                    background: rgba(0,0,0,0.5);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    opacity: 0;
                    transition: all 0.3s ease;
                    pointer-events: none; /* 让鼠标事件穿透到下层图片 */
                }
                
                .preview-item:hover .overlay {
                    opacity: 1;
                }
                
                /* 删除按钮需要响应点击 */
                .preview-item .delete-btn {
                    pointer-events: auto; /* 恢复按钮的点击事件 */
                }
                
                .preview-item .delete-btn {
                    background: rgba(245,34,45,0.9);
                    color: #fff;
                    border: none;
                    border-radius: 50%;
                    width: 36px;
                    height: 36px;
                    cursor: pointer;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    transition: all 0.3s ease;
                    margin-right: 8px;
                }
                
                .preview-item .delete-btn:hover {
                    background: #f5222d;
                    transform: scale(1.1);
                }
                
                .preview-item .order-badge {
                    position: absolute;
                    top: 8px;
                    left: 8px;
                    background: rgba(102,126,234,0.9);
                    color: #fff;
                    border-radius: 50%;
                    width: 28px;
                    height: 28px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-size: 0.85rem;
                    font-weight: 600;
                    box-shadow: 0 2px 8px rgba(0,0,0,0.2);
                }
                
                .upload-progress {
                    margin-top: 15px;
                }
                
                .progress-bar {
                    height: 8px;
                    background: #e8e8e8;
                    border-radius: 4px;
                    overflow: hidden;
                    margin-bottom: 8px;
                }
                
                .progress-fill {
                    height: 100%;
                    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
                    transition: width 0.3s ease;
                    border-radius: 4px;
                }
                
                .progress-text {
                    font-size: 0.85rem;
                    color: #999;
                    text-align: center;
                    display: block;
                }
                
                /* 拖拽时的样式 */
                .preview-item.dragging {
                    opacity: 0.5;
                    transform: scale(1.05);
                }
                
                .preview-item.drag-over {
                    border: 2px dashed #667eea;
                }
            </style>
        `;
    }
    
    /**
     * 绑定事件
     */
    bindEvents() {
        const uploadArea = document.getElementById('uploadArea');
        const fileInput = document.getElementById('fileInput');
        
        // 点击上传
        uploadArea.addEventListener('click', () => {
            fileInput.click();
        });
        
        // 文件选择
        fileInput.addEventListener('change', (e) => {
            this.handleFiles(e.target.files);
            fileInput.value = ''; // 清空，允许重复选择同一文件
        });
        
        // 拖拽上传
        uploadArea.addEventListener('dragover', (e) => {
            e.preventDefault();
            uploadArea.classList.add('drag-over');
        });
        
        uploadArea.addEventListener('dragleave', () => {
            uploadArea.classList.remove('drag-over');
        });
        
        uploadArea.addEventListener('drop', (e) => {
            e.preventDefault();
            uploadArea.classList.remove('drag-over');
            this.handleFiles(e.dataTransfer.files);
        });
    }
    
    /**
     * 处理文件
     */
    async handleFiles(fileList) {
        if (this.uploading) return;
        
        const files = Array.from(fileList);
        
        // 检查数量限制
        if (this.files.length + files.length > this.options.maxFiles) {
            this.showMessage(`最多只能上传${this.options.maxFiles}张图片`, 'error');
            return;
        }
        
        // 验证并上传每个文件
        for (const file of files) {
            // 检查文件大小
            if (file.size > this.options.maxSize * 1024 * 1024) {
                this.showMessage(`文件"${file.name}"超过${this.options.maxSize}MB 限制`, 'error');
                continue;
            }
            
            // 检查文件类型
            if (!file.type.startsWith('image/')) {
                this.showMessage(`文件"${file.name}"不是图片`, 'error');
                continue;
            }
            
            // 上传文件
            await this.uploadFile(file);
        }
        
        // 触发回调
        this.options.onFilesChange(this.files);
    }
    
    /**
     * 上传单个文件
     */
    async uploadFile(file) {
        const formData = new FormData();
        formData.append('file', file);
        
        this.showProgress(true);
        this.uploading = true;
        
        try {
            const response = await fetch(this.options.uploadUrl, {
                method: 'POST',
                body: formData
            });
            
            const result = await response.json();
            
            if (result.code === 0 || result.code === 200) {
                // 添加到文件列表
                const fileInfo = {
                    url: result.data.url,
                    thumbnailUrl: result.data.thumbnailUrl || result.data.url,
                    filename: result.data.filename,
                    size: result.data.size,
                    uploadedAt: new Date()
                };
                
                this.files.push(fileInfo);
                this.updatePreviewList();
                this.options.onUploadComplete(fileInfo);
                this.showMessage('上传成功', 'success');
            } else {
                this.showMessage(result.message || '上传失败', 'error');
            }
        } catch (error) {
            console.error('上传失败:', error);
            this.showMessage('上传失败：' + error.message, 'error');
        } finally {
            this.showProgress(false);
            this.uploading = false;
        }
    }
    
    /**
     * 更新预览列表
     */
    updatePreviewList() {
        const previewList = document.getElementById('previewList');
        if (!previewList) return;
        
        if (this.files.length === 0) {
            previewList.innerHTML = '';
            return;
        }
        
        previewList.innerHTML = this.files.map((file, index) => `
            <div class="preview-item" data-index="${index}" draggable="true">
                <img src="${file.thumbnailUrl || file.url}" alt="${file.filename}" loading="lazy" data-image-index="${index}">
                <div class="order-badge">${index + 1}</div>
                <div class="overlay">
                    <button class="delete-btn" onclick="uploader.deleteFile(${index})">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <polyline points="3 6 5 6 21 6"></polyline>
                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                        </svg>
                    </button>
                </div>
            </div>
        `).join('');
        
        // 绑定图片点击事件
        const images = previewList.querySelectorAll('.preview-item img');
        images.forEach(img => {
            img.addEventListener('click', (e) => {
                e.stopPropagation(); // 阻止冒泡
                const index = parseInt(img.dataset.imageIndex);
                this.viewImage(index);
            });
        });
        
        // 绑定拖拽排序事件
        this.bindDragSort();
    }
    
    /**
     * 绑定拖拽排序
     */
    bindDragSort() {
        const items = document.querySelectorAll('.preview-item');
        let draggedItem = null;
        
        items.forEach(item => {
            item.addEventListener('dragstart', (e) => {
                draggedItem = item;
                item.classList.add('dragging');
                e.dataTransfer.effectAllowed = 'move';
            });
            
            item.addEventListener('dragend', () => {
                item.classList.remove('dragging');
                draggedItem = null;
            });
            
            item.addEventListener('dragover', (e) => {
                e.preventDefault();
                if (draggedItem !== item) {
                    item.classList.add('drag-over');
                }
            });
            
            item.addEventListener('dragleave', () => {
                item.classList.remove('drag-over');
            });
            
            item.addEventListener('drop', (e) => {
                e.stopPropagation();
                e.preventDefault();
                
                if (draggedItem !== item) {
                    item.classList.remove('drag-over');
                    
                    const fromIndex = parseInt(draggedItem.dataset.index);
                    const toIndex = parseInt(item.dataset.index);
                    
                    // 交换数组元素
                    const temp = this.files[fromIndex];
                    this.files.splice(fromIndex, 1);
                    this.files.splice(toIndex, 0, temp);
                    
                    this.updatePreviewList();
                    this.options.onFilesChange(this.files);
                }
            });
        });
    }
    
    /**
     * 查看大图
     */
    viewImage(index) {
        if (index < 0 || index >= this.files.length) return;
        
        const file = this.files[index];
        const imageUrl = file.url;
        
        // 保存当前的滚动位置
        const scrollY = window.scrollY;
        
        // 创建灯箱
        const lightbox = document.createElement('div');
        lightbox.className = 'image-lightbox';
        lightbox.innerHTML = `
            <div class="lightbox-overlay"></div>
            <div class="lightbox-content">
                <button class="lightbox-close">&times;</button>
                <img src="${imageUrl}" alt="查看大图">
                <div class="lightbox-info">
                    <span class="lightbox-filename">${file.filename}</span>
                    <span class="lightbox-size">${(file.size / 1024).toFixed(2)} KB</span>
                </div>
            </div>
        `;
        
        document.body.appendChild(lightbox);
        
        // 阻止背景滚动
        document.body.style.overflow = 'hidden';
        
        // 关闭灯箱的函数
        const closeLightbox = () => {
            lightbox.style.animation = 'lightboxFadeIn 0.3s ease reverse';
            setTimeout(() => {
                lightbox.remove();
                document.body.style.overflow = ''; // 恢复滚动
            }, 300);
        };
        
        // 绑定关闭事件
        const overlay = lightbox.querySelector('.lightbox-overlay');
        const closeBtn = lightbox.querySelector('.lightbox-close');
        
        overlay.addEventListener('click', closeLightbox);
        closeBtn.addEventListener('click', closeLightbox);
        
        // 按 ESC 键关闭
        const escHandler = (e) => {
            if (e.key === 'Escape') {
                closeLightbox();
                document.removeEventListener('keydown', escHandler);
            }
        };
        document.addEventListener('keydown', escHandler);
    }
    
    /**
     * 删除文件
     */
    deleteFile(index) {
        if (confirm('确定要删除这张图片吗？')) {
            this.files.splice(index, 1);
            this.updatePreviewList();
            this.options.onFilesChange(this.files);
            this.showMessage('已删除', 'success');
        }
    }
    
    /**
     * 显示进度条
     */
    showProgress(show) {
        const progress = document.getElementById('uploadProgress');
        if (progress) {
            progress.style.display = show ? 'block' : 'none';
        }
    }
    
    /**
     * 显示消息提示
     */
    showMessage(message, type = 'info') {
        // 简单实现，实际项目中可以使用更好的 UI 组件
        const colors = {
            success: '#52c41a',
            error: '#f5222d',
            warning: '#faad14',
            info: '#1890ff'
        };
        
        console.log(`[${type.toUpperCase()}] ${message}`);
        
        // 创建临时提示
        const toast = document.createElement('div');
        toast.textContent = message;
        toast.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: ${colors[type]};
            color: #fff;
            padding: 12px 24px;
            border-radius: 8px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.2);
            z-index: 10000;
            animation: slideInRight 0.3s ease;
        `;
        
        document.body.appendChild(toast);
        
        setTimeout(() => {
            toast.style.animation = 'slideOutRight 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }
    
    /**
     * 获取已上传的文件列表
     */
    getFiles() {
        return this.files;
    }
    
    /**
     * 清空文件列表
     */
    clear() {
        this.files = [];
        this.updatePreviewList();
    }
}

// 添加动画样式
const style = document.createElement('style');
style.textContent = `
    @keyframes slideInRight {
        from {
            transform: translateX(400px);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
    
    @keyframes slideOutRight {
        from {
            transform: translateX(0);
            opacity: 1;
        }
        to {
            transform: translateX(400px);
            opacity: 0;
        }
    }
    
    @keyframes lightboxFadeIn {
        from {
            opacity: 0;
        }
        to {
            opacity: 1;
        }
    }
    
    @keyframes lightboxZoomIn {
        from {
            transform: scale(0.9);
            opacity: 0;
        }
        to {
            transform: scale(1);
            opacity: 1;
        }
    }
    
    .image-lightbox {
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        z-index: 99999;
        display: flex;
        align-items: center;
        justify-content: center;
        animation: lightboxFadeIn 0.3s ease;
    }
    
    .lightbox-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.9);
        backdrop-filter: blur(5px);
        cursor: pointer;
    }
    
    .lightbox-content {
        position: relative;
        z-index: 1;
        max-width: 90vw;
        max-height: 90vh;
        background: #fff;
        border-radius: 12px;
        overflow: hidden;
        box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
        animation: lightboxZoomIn 0.3s ease;
    }
    
    .lightbox-content img {
        max-width: 100%;
        max-height: 80vh;
        display: block;
        object-fit: contain;
    }
    
    .lightbox-close {
        position: absolute;
        top: 15px;
        right: 15px;
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: rgba(0, 0, 0, 0.6);
        color: #fff;
        border: none;
        font-size: 28px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s ease;
        z-index: 2;
    }
    
    .lightbox-close:hover {
        background: rgba(0, 0, 0, 0.9);
        transform: scale(1.1);
    }
    
    .lightbox-info {
        padding: 15px 20px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    
    .lightbox-filename {
        font-weight: 600;
        font-size: 14px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 300px;
    }
    
    .lightbox-size {
        font-size: 13px;
        opacity: 0.9;
        background: rgba(255, 255, 255, 0.2);
        padding: 4px 12px;
        border-radius: 12px;
    }
`;
document.head.appendChild(style);
