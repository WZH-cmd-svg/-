/**
 * 分类选择器组件
 * 支持单选/多选，支持层级选择
 * 
 * @usage:
 *   <select id="categorySelect"></select>
 *   <script>
 *     const categorySelector = new CategorySelector('#categorySelect', {
 *       multiple: false,        // 是否多选
 *       placeholder: '请选择分类',
 *       required: true,         // 是否必填
 *       onChange: function(value) { console.log(value); }
 *     });
 *   </script>
 */
class CategorySelector {
    constructor(selector, options = {}) {
        this.$element = $(selector);
        if (!this.$element.length) {
            console.error('CategorySelector: 元素不存在', selector);
            return;
        }

        this.options = {
            multiple: false,
            placeholder: '请选择分类',
            required: false,
            onChange: null,
            apiUrl: '/category/api/list',
            ...options
        };

        this.categories = [];
        this.selectedValue = null;
        
        this.init();
    }

    async init() {
        this.render();
        await this.loadCategories();
        this.bindEvents();
    }

    render() {
        const multipleAttr = this.options.multiple ? 'multiple' : '';
        const requiredAttr = this.options.required ? 'required' : '';
        
        this.$element.addClass('form-control category-select');
        this.$element.attr('multiple', multipleAttr);
        this.$element.attr('required', requiredAttr);
        
        // 设置默认选项
        let html = `<option value="">${this.options.placeholder}</option>`;
        this.$element.html(html);
    }

    async loadCategories() {
        try {
            const response = await $.ajax({
                url: this.options.apiUrl,
                method: 'GET',
                dataType: 'json'
            });

            if (response.code === 200 && response.data) {
                this.categories = response.data;
                this.populateCategories(response.data);
            }
        } catch (error) {
            console.error('加载分类失败:', error);
            this.showError('加载分类失败');
        }
    }

    populateCategories(categories) {
        categories.forEach(category => {
            const option = $('<option></option>')
                .val(category.id)
                .text(category.name);
            
            this.$element.append(option);
        });
    }

    bindEvents() {
        this.$element.on('change', (e) => {
            const value = this.getValue();
            this.selectedValue = value;
            
            if (typeof this.options.onChange === 'function') {
                this.options.onChange(value, this.getCategoryById(value));
            }
        });
    }

    getValue() {
        return this.$element.val();
    }

    setValue(value) {
        this.$element.val(value).trigger('change');
    }

    getCategoryById(id) {
        return this.categories.find(cat => cat.id == id);
    }

    getAllCategories() {
        return this.categories;
    }

    showError(message) {
        const errorHtml = `
            <option disabled selected>${message}</option>
        `;
        this.$element.html(errorHtml);
    }

    refresh() {
        this.render();
        this.loadCategories();
    }
}
